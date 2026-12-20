import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type Conta={id:number;saldo:number;ativa:boolean};
type Categoria={id:number};
type Transacao={id:number};
const data=(()=>{const d=new Date();return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`})();
async function conta(api:Awaited<ReturnType<typeof loginAdmin>>,suffix:string,saldo:number){
 const r=await api.post('/api/contas',{nome:`QA_DASH_${suffix}`,nomeBanco:`Banco DASH ${suffix}`,tipoConta:'CONTA_CORRENTE',moeda:'BRL',saldo,ativa:true});
 expect(r.status()).toBe(201);return await r.json() as Conta;
}
async function categoria(api:Awaited<ReturnType<typeof loginAdmin>>,suffix:string,tipoCategoria:'RECEITA'|'DESPESA'){
 const r=await api.post('/api/categorias',{nome:`QA_DASH_${tipoCategoria}_${suffix}`,descricao:'QA dashboard',tipoCategoria,ativa:true});
 expect(r.status()).toBe(201);return await r.json() as Categoria;
}
test.describe('Dashboard - resumo, cálculos e isolamento',()=>{
 test('estrutura e indicadores principais são retornados',async()=>{
  const api=await loginAdmin();
  try{
   const r=await api.get('/api/dashboard');expect(r.status()).toBe(200);const d=await r.json();
   for(const field of ['saldoTotal','totalInvestido','patrimonioTotal','totalReceitas','totalDespesas','saldoMes','quantidadeContas','quantidadeTransacoes'])expect(d[field],`campo ${field}`).not.toBeUndefined();
   expect(Array.isArray(d.evolucaoMensal)).toBe(true);expect(d.evolucaoMensal).toHaveLength(12);
   expect(Array.isArray(d.despesasPorCategoria)).toBe(true);
   expect(Array.isArray(d.saldoPorBanco)).toBe(true);
   expect(Array.isArray(d.resultadoPorBanco)).toBe(true);
   expect(Number(d.saldoMes)).toBeCloseTo(Number(d.totalReceitas)-Number(d.totalDespesas),2);
   expect(Number(d.patrimonioTotal)).toBeCloseTo(Number(d.saldoTotal)+Number(d.totalInvestido),2);
  }finally{await api.close();}
 });
 test.skip(!env.allowMutations,'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');
 test('indicadores do mês refletem receita, despesa e saldo da conta de teste',async()=>{
  const api=await loginAdmin();let contaId:number|undefined;const cats:number[]=[];const txs:number[]=[];
  try{
   const suffix=`${Date.now()}`;const c=await conta(api,suffix,1000);contaId=c.id;
   const receita=await categoria(api,suffix,'RECEITA');cats.push(receita.id);
   const despesa=await categoria(api,suffix,'DESPESA');cats.push(despesa.id);
   const beforeR=await api.get('/api/dashboard');expect(beforeR.status()).toBe(200);const before=await beforeR.json();
   const r=await api.post('/api/transacoes',{descricao:`QA_DASH_REC_${suffix}`,valor:200,data,tipoTransacao:'RECEITA',contaId:c.id,categoriaId:receita.id});
   expect(r.status()).toBe(201);txs.push((await r.json() as Transacao).id);
   const d=await api.post('/api/transacoes',{descricao:`QA_DASH_DESP_${suffix}`,valor:75,data,tipoTransacao:'DESPESA',contaId:c.id,categoriaId:despesa.id});
   expect(d.status()).toBe(201);txs.push((await d.json() as Transacao).id);
   const afterR=await api.get('/api/dashboard');expect(afterR.status()).toBe(200);const after=await afterR.json();
   expect(Number(after.saldoTotal)-Number(before.saldoTotal)).toBeCloseTo(125,2);
   expect(Number(after.totalReceitas)-Number(before.totalReceitas)).toBeCloseTo(200,2);
   expect(Number(after.totalDespesas)-Number(before.totalDespesas)).toBeCloseTo(75,2);
   expect(Number(after.saldoMes)-Number(before.saldoMes)).toBeCloseTo(125,2);
   expect(Number(after.patrimonioTotal)-Number(before.patrimonioTotal)).toBeCloseTo(125,2);
   expect(after.saldoPorBanco.some((x:any)=>x.banco===`Banco DASH ${suffix}`&&Number(x.saldo)===1125)).toBe(true);
   expect(after.despesasPorCategoria.some((x:any)=>x.categoria===`QA_DASH_DESPESA_${suffix}`&&Number(x.valor)===75)).toBe(true);
  }finally{
   for(const id of txs)await api.delete(`/api/transacoes/${id}`);
   for(const id of cats)await api.delete(`/api/categorias/${id}`);
   if(contaId!==undefined)await api.delete(`/api/contas/${contaId}`);
   await api.close();
  }
 });
 test('ADMIN não recebe dados privados do dashboard do USER',async()=>{
  const user=await loginUser();const admin=await loginAdmin();let contaId:number|undefined;let categoriaId:number|undefined;let transacaoId:number|undefined;
  try{
   const suffix=`${Date.now()}`;const c=await conta(user,suffix,500);contaId=c.id;
   const cat=await categoria(user,suffix,'RECEITA');categoriaId=cat.id;
   const created=await user.post('/api/transacoes',{descricao:`QA_DASH_USER_${suffix}`,valor:90,data,tipoTransacao:'RECEITA',contaId:c.id,categoriaId:cat.id});
   expect(created.status()).toBe(201);transacaoId=(await created.json() as Transacao).id;
   const userR=await user.get('/api/dashboard');const adminR=await admin.get('/api/dashboard');
   expect(userR.status()).toBe(200);expect(adminR.status()).toBe(200);
   const userD=await userR.json();const adminD=await adminR.json();
   expect(Number(userD.saldoTotal)).toBeGreaterThanOrEqual(590);
   expect(Number(adminD.saldoTotal)).not.toBe(Number(userD.saldoTotal));
   expect(adminD.saldoPorBanco.some((x:any)=>x.banco===`Banco DASH ${suffix}`)).toBe(false);
  }finally{
   if(transacaoId!==undefined)await user.delete(`/api/transacoes/${transacaoId}`);
   if(categoriaId!==undefined)await user.delete(`/api/categorias/${categoriaId}`);
   if(contaId!==undefined)await user.delete(`/api/contas/${contaId}`);
   await Promise.all([user.close(),admin.close()]);
  }
 });
});
