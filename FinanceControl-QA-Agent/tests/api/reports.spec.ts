import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type Conta = { id: number; saldo: number; ativa: boolean };
type Categoria = { id: number };
type Transacao = { id: number; valor: number; tipoTransacao: string };

const hoje = new Date();
const dataHoje = `${hoje.getFullYear()}-${String(hoje.getMonth()+1).padStart(2,'0')}-${String(hoje.getDate()).padStart(2,'0')}`;
const inicioAno = `${hoje.getFullYear()}-01-01`;
const fimAno = `${hoje.getFullYear()}-12-31`;

const contaPayload = (suffix: string, saldo = 1000) => ({
  nome: `QA_REL_CONTA_${suffix}`, nomeBanco: `Banco QA ${suffix}`,
  tipoConta: 'CONTA_CORRENTE', moeda: 'BRL', saldo, ativa: true,
});
const categoriaPayload = (suffix: string, tipoCategoria: 'RECEITA'|'DESPESA') => ({
  nome: `QA_REL_${tipoCategoria}_${suffix}`, descricao: 'QA relatórios',
  tipoCategoria, ativa: true,
});
async function criarConta(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string, saldo=1000) {
  const r=await api.post('/api/contas',contaPayload(suffix,saldo)); expect(r.status()).toBe(201); return await r.json() as Conta;
}
async function criarCategoria(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string, tipo: 'RECEITA'|'DESPESA') {
  const r=await api.post('/api/categorias',categoriaPayload(suffix,tipo)); expect(r.status()).toBe(201); return await r.json() as Categoria;
}
async function criarTransacao(api: Awaited<ReturnType<typeof loginAdmin>>, contaId:number,categoriaId:number,tipoTransacao:'RECEITA'|'DESPESA',valor:number,descricao:string,data=dataHoje) {
  const r=await api.post('/api/transacoes',{descricao,valor,data,tipoTransacao,contaId,categoriaId});
  expect(r.status()).toBe(201); return await r.json() as Transacao;
}
async function inativar(api: Awaited<ReturnType<typeof loginAdmin>>, id?:number) {
  if(id!==undefined) await api.delete(`/api/contas/${id}`);
}

test.describe('Relatórios - consistência, filtros e validações',()=>{
  test.skip(!env.allowMutations,'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('extrato, movimentações e despesas refletem exatamente as transações do período',async()=>{
    const api=await loginAdmin(); let contaId:number|undefined; const categorias:number[]=[]; const transacoes:number[]=[];
    try {
      const suffix=`${Date.now()}`; const conta=await criarConta(api,suffix,1000); contaId=conta.id;
      const rec=await criarCategoria(api,suffix,'RECEITA'); categorias.push(rec.id);
      const desp=await criarCategoria(api,suffix,'DESPESA'); categorias.push(desp.id);
      const query=`dataInicio=${dataHoje}&dataFim=${dataHoje}`;
      const baselineResponse=await api.get(`/api/relatorios/extrato?${query}`);
      expect(baselineResponse.status()).toBe(200);
      const baseline=await baselineResponse.json();
      const baselineBrl=baseline.totaisPorMoeda.find((x:any)=>x.moeda==='BRL') ?? {receitas:0,despesas:0};

      const r=await criarTransacao(api,conta.id,rec.id,'RECEITA',250,`QA_REL_RECEITA_${suffix}`); transacoes.push(r.id);
      const d1=await criarTransacao(api,conta.id,desp.id,'DESPESA',40,`QA_REL_DESPESA1_${suffix}`); transacoes.push(d1.id);
      const d2=await criarTransacao(api,conta.id,desp.id,'DESPESA',60,`QA_REL_DESPESA2_${suffix}`); transacoes.push(d2.id);

      const [extratoR,movR,catR]=await Promise.all([
        api.get(`/api/relatorios/extrato?${query}`),
        api.get(`/api/relatorios/movimentacoes-por-conta?${query}`),
        api.get(`/api/relatorios/despesas-por-categoria?${query}`),
      ]);
      for(const response of [extratoR,movR,catR]) expect(response.status()).toBe(200);
      const extrato=await extratoR.json(); const mov=await movR.json(); const despesas=await catR.json();
      const lancamentos=extrato.lancamentos.filter((x:any)=>transacoes.includes(x.id));
      expect(lancamentos).toHaveLength(3);
      const total=extrato.totaisPorMoeda.find((x:any)=>x.moeda==='BRL');
      expect(Number(total.receitas)-Number(baselineBrl.receitas)).toBeCloseTo(250,2);
      expect(Number(total.despesas)-Number(baselineBrl.despesas)).toBeCloseTo(100,2);
      expect(Number(total.resultado)-Number(baselineBrl.receitas)+Number(baselineBrl.despesas)).toBeCloseTo(150,2);
      const grupo=mov.contas.find((x:any)=>x.contaId===conta.id);
      expect(grupo).toBeTruthy(); expect(Number(grupo.receitas)).toBe(250); expect(Number(grupo.despesas)).toBe(100);
      expect(grupo.quantidadeMovimentacoes).toBe(3);
      const categoria=despesas.categorias.find((x:any)=>x.categoriaId===desp.id);
      expect(categoria).toBeTruthy(); expect(Number(categoria.totalDespesas)).toBe(100); expect(Number(categoria.percentual)).toBe(100);
      expect(despesas.categorias.some((x:any)=>x.categoriaId===rec.id)).toBe(false);
    } finally {
      for(const id of transacoes) await api.delete(`/api/transacoes/${id}`);
      for(const id of categorias) await api.delete(`/api/categorias/${id}`);
      await inativar(api,contaId); await api.close();
    }
  });

  test('posição patrimonial acompanha saldo da conta e mantém patrimônio por moeda',async()=>{
    const api=await loginAdmin(); let contaId:number|undefined;
    try{
      const conta=await criarConta(api,`${Date.now()}`,725.50); contaId=conta.id;
      const response=await api.get('/api/relatorios/posicao-patrimonial'); expect(response.status()).toBe(200);
      const body=await response.json();
      const brl=body.posicoesPorMoeda.find((x:any)=>x.moeda==='BRL');
      expect(brl).toBeTruthy();
      expect(Number(brl.saldoContas)).toBeGreaterThanOrEqual(725.50);
      expect(Number(brl.patrimonioTotal)).toBeCloseTo(Number(brl.saldoContas)+Number(brl.investimentosLiquidos),2);
    }finally{await inativar(api,contaId);await api.close();}
  });

  test('evolução mensal retorna os meses do ano e agrega valores por moeda',async()=>{
    const api=await loginAdmin(); let contaId:number|undefined; const categorias:number[]=[]; const transacoes:number[]=[];
    try{
      const suffix=`${Date.now()}`; const conta=await criarConta(api,suffix); contaId=conta.id;
      const rec=await criarCategoria(api,suffix,'RECEITA');categorias.push(rec.id);
      const desp=await criarCategoria(api,suffix,'DESPESA');categorias.push(desp.id);
      const r=await criarTransacao(api,conta.id,rec.id,'RECEITA',321,`QA_EV_REC_${suffix}`);transacoes.push(r.id);
      const d=await criarTransacao(api,conta.id,desp.id,'DESPESA',21,`QA_EV_DESP_${suffix}`);transacoes.push(d.id);
      const response=await api.get(`/api/relatorios/evolucao-mensal?ano=${hoje.getFullYear()}`);
      expect(response.status()).toBe(200);const body=await response.json();
      expect(body.ano).toBe(hoje.getFullYear());
      const meses=body.meses.filter((x:any)=>x.moeda==='BRL');
      expect(meses).toHaveLength(12);
      const atual=meses.find((x:any)=>x.mes===`${hoje.getFullYear()}-${String(hoje.getMonth()+1).padStart(2,'0')}`);
      expect(atual).toBeTruthy();
      expect(Number(atual.receitas)).toBeGreaterThanOrEqual(321);
      expect(Number(atual.despesas)).toBeGreaterThanOrEqual(21);
    }finally{
      for(const id of transacoes)await api.delete(`/api/transacoes/${id}`);
      for(const id of categorias)await api.delete(`/api/categorias/${id}`);
      await inativar(api,contaId);await api.close();
    }
  });

  test('rejeita período invertido e ano inválido',async()=>{
    const api=await loginAdmin();
    try{
      expect([400,422]).toContain((await api.get(`/api/relatorios/extrato?dataInicio=${fimAno}&dataFim=${inicioAno}`)).status());
      expect([400,422]).toContain((await api.get('/api/relatorios/evolucao-mensal?ano=1800')).status());
    }finally{await api.close();}
  });

  for(const [role,login] of [['ADMIN',loginAdmin],['USER',loginUser]] as const){
    test(`${role}: relatórios retornam a estrutura contratada`,async()=>{
      const api=await login();
      try{
        const [p,a,s,e,c]=await Promise.all([
          api.get('/api/relatorios/posicao-patrimonial'),
          api.get(`/api/relatorios/movimentacoes-por-conta?dataInicio=${inicioAno}&dataFim=${fimAno}`),
          api.get(`/api/relatorios/extrato?dataInicio=${inicioAno}&dataFim=${fimAno}`),
          api.get(`/api/relatorios/evolucao-mensal?ano=${hoje.getFullYear()}`),
          api.get(`/api/relatorios/despesas-por-categoria?dataInicio=${inicioAno}&dataFim=${fimAno}`),
        ]);
        for(const r of [p,a,s,e,c])expect(r.status()).toBe(200);
        expect(Array.isArray((await p.json()).posicoesPorMoeda)).toBe(true);
        expect(Array.isArray((await a.json()).contas)).toBe(true);
        expect(Array.isArray((await s.json()).lancamentos)).toBe(true);
        expect(Array.isArray((await s.json()).totaisPorMoeda)).toBe(true);
        expect(Array.isArray((await e.json()).meses)).toBe(true);
        expect(Array.isArray((await c.json()).categorias)).toBe(true);
      }finally{await api.close();}
    });
  }
});
