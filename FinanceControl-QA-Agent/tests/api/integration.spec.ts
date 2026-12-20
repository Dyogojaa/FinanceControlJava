import { test, expect } from '@playwright/test';
import { loginAdmin } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type Api = Awaited<ReturnType<typeof loginAdmin>>;
type Conta = { id:number; saldo:number; moeda:string; ativa:boolean };
type Categoria = { id:number; nome:string };
type Investimento = { id:number; valorAplicado:number };
type Fatura = { id:number; mesReferencia:string; valorTotal:number; valorPago:number; valorAberto:number; status:string };
type Dashboard = { saldoTotal:number; totalInvestido:number; patrimonioTotal:number; totalReceitas:number; totalDespesas:number };

const hoje = new Date().toISOString().slice(0,10);
const mesAtual = `${hoje.slice(0,7)}-01`;
const contaPayload = (nome:string,saldo:number)=>({nome,nomeBanco:'Banco QA E2E',tipoConta:'CONTA_CORRENTE',moeda:'BRL',saldo,ativa:true});

async function criarConta(api:Api,nome:string,saldo:number){
 const r=await api.post('/api/contas',contaPayload(nome,saldo));expect(r.status()).toBe(201);return await r.json() as Conta;
}
async function criarCategoria(api:Api,nome:string,tipoCategoria:'RECEITA'|'DESPESA'){
 const r=await api.post('/api/categorias',{nome,descricao:'Categoria fluxo integrado QA',tipoCategoria,ativa:true});expect(r.status()).toBe(201);return await r.json() as Categoria;
}
async function saldo(api:Api,id:number){const r=await api.get(`/api/contas/${id}`);expect(r.status()).toBe(200);return Number((await r.json() as Conta).saldo);}
async function dashboard(api:Api){const r=await api.get('/api/dashboard');expect(r.status()).toBe(200);return await r.json() as Dashboard;}
async function inativar(api:Api,id?:number){if(id!==undefined){const r=await api.delete(`/api/contas/${id}`);expect([200,204,404]).toContain(r.status());}}

test.describe('Fluxo integrado - ciclo financeiro ponta a ponta',()=>{
 test.skip(!env.allowMutations,'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

 test('concilia transações, transferência, investimento, resgate, cartão, fatura, Dashboard e posição patrimonial',async()=>{
  const api=await loginAdmin();
  let contaPrincipalId:number|undefined;let contaReservaId:number|undefined;
  const transacoes:number[]=[];
  try{
   const suffix=`${Date.now()}`;
   const dashboardAntes=await dashboard(api);
   const contaAntesR=await api.get('/api/relatorios/posicao-patrimonial');expect(contaAntesR.status()).toBe(200);
   const posicaoAntes=await contaAntesR.json();
   const patrimonioAntes=Number(posicaoAntes.posicoesPorMoeda.find((x:any)=>x.moeda==='BRL')?.patrimonioTotal??0);

   // 1. Duas contas e categorias para movimentações.
   const principal=await criarConta(api,`QA_E2E_PRINCIPAL_${suffix}`,5000);contaPrincipalId=principal.id;
   const reserva=await criarConta(api,`QA_E2E_RESERVA_${suffix}`,500);contaReservaId=reserva.id;
   const categoriaReceita=await criarCategoria(api,`QA_E2E_RECEITA_${suffix}`,'RECEITA');
   const categoriaDespesa=await criarCategoria(api,`QA_E2E_DESPESA_${suffix}`,'DESPESA');

   // 2. Receita de R$ 1.000 e despesa de R$ 200.
   const receita=await api.post('/api/transacoes',{descricao:`QA_E2E_RECEITA_${suffix}`,valor:1000,data:hoje,tipoTransacao:'RECEITA',contaId:principal.id,categoriaId:categoriaReceita.id});
   expect(receita.status()).toBe(201);transacoes.push(Number((await receita.json()).id));
   const despesa=await api.post('/api/transacoes',{descricao:`QA_E2E_DESPESA_${suffix}`,valor:200,data:hoje,tipoTransacao:'DESPESA',contaId:principal.id,categoriaId:categoriaDespesa.id});
   expect(despesa.status()).toBe(201);transacoes.push(Number((await despesa.json()).id));
   expect(await saldo(api,principal.id)).toBe(5800);

   // 3. Transferência de R$ 500 entre as contas.
   const transferencia=await api.post('/api/transferencias',{descricao:`QA_E2E_TRANSFERENCIA_${suffix}`,valor:500,data:hoje,contaOrigemId:principal.id,contaDestinoId:reserva.id});
   expect(transferencia.status()).toBe(201);
   expect(await saldo(api,principal.id)).toBe(5300);
   expect(await saldo(api,reserva.id)).toBe(1000);

   // 4. Aplicação de R$ 1.000 e resgate de R$ 300.
   const aplicacao=await api.post('/api/investimentos',{nome:`QA_E2E_CDB_${suffix}`,nomeInstituicao:'Banco QA E2E',tipoInvestimento:'CDB',indexador:'CDI',taxaPercentual:100,valorAplicado:1000,moeda:'BRL',dataAplicacao:hoje,dataVencimento:'2027-12-20',liquidezDiaria:true,contaOrigemId:principal.id});
   expect(aplicacao.status()).toBe(201);const investimento=await aplicacao.json() as Investimento;
   expect(await saldo(api,principal.id)).toBe(4300);
   const resgate=await api.post('/api/investimentos/resgates',{investimentoId:investimento.id,contaDestinoId:reserva.id,valor:300,dataResgate:hoje,descricao:`QA_E2E_RESGATE_${suffix}`});
   expect(resgate.status()).toBe(201);
   expect(await saldo(api,reserva.id)).toBe(1300);
   const historico=await api.get(`/api/investimentos/${investimento.id}/resgates`);expect(historico.status()).toBe(200);
   expect((await historico.json()).length).toBe(1);

   // 5. Compra no cartão não debita a conta; pagamento da fatura debita R$ 250.
   const cartaoR=await api.post('/api/cartoes',{nome:`QA_E2E_CARTAO_${suffix}`,banco:'Banco QA E2E',bandeira:'Visa',ultimosQuatroDigitos:'4321',limite:1000,diaFechamento:31,diaVencimento:10,contaPagamentoId:principal.id});
   expect(cartaoR.status()).toBe(201);const cartao=await cartaoR.json();
   const compra=await api.post('/api/cartoes/compras',{descricao:`QA_E2E_COMPRA_${suffix}`,valorTotal:250,dataCompra:hoje,quantidadeParcelas:1,cartaoId:cartao.id,categoriaId:categoriaDespesa.id});
   expect(compra.status()).toBe(201);expect(await saldo(api,principal.id)).toBe(4300);
   const faturasR=await api.get(`/api/cartoes/${cartao.id}/faturas`);expect(faturasR.status()).toBe(200);
   const faturas=await faturasR.json() as Fatura[];
   const fatura=faturas.find(x=>x.mesReferencia.slice(0,7)===hoje.slice(0,7));expect(fatura).toBeTruthy();
   expect(Number(fatura!.valorTotal)).toBe(250);
   const fechar=await api.post(`/api/cartoes/${cartao.id}/faturas/${mesAtual}/fechar`);expect(fechar.status()).toBe(200);
   const pagar=await api.post(`/api/cartoes/faturas/${fatura!.id}/pagamentos`,{valor:250,dataPagamento:hoje,contaId:principal.id});
   expect(pagar.status()).toBe(200);expect((await pagar.json() as Fatura).status).toBe('PAGA');
   expect(await saldo(api,principal.id)).toBe(4050);

   // 6. Conferência consolidada: saldos iniciais R$ 5.500 + movimentação líquida -R$ 150 = contas R$ 5.350; investimento líquido R$ 700; patrimônio incremental R$ 6.050.
   expect(await saldo(api,principal.id)+await saldo(api,reserva.id)).toBe(5350);
   const dashboardDepois=await dashboard(api);
   expect(Number(dashboardDepois.saldoTotal)-Number(dashboardAntes.saldoTotal)).toBeCloseTo(5350,2);
   expect(Number(dashboardDepois.totalInvestido)-Number(dashboardAntes.totalInvestido)).toBeCloseTo(700,2);
   expect(Number(dashboardDepois.patrimonioTotal)-Number(dashboardAntes.patrimonioTotal)).toBeCloseTo(6050,2);
   expect(Number(dashboardDepois.patrimonioTotal)).toBeCloseTo(Number(dashboardDepois.saldoTotal)+Number(dashboardDepois.totalInvestido),2);

   const posicaoDepoisR=await api.get('/api/relatorios/posicao-patrimonial');expect(posicaoDepoisR.status()).toBe(200);
   const posicaoDepois=await posicaoDepoisR.json();
   const patrimonioDepois=Number(posicaoDepois.posicoesPorMoeda.find((x:any)=>x.moeda==='BRL')?.patrimonioTotal??0);
   expect(patrimonioDepois-patrimonioAntes).toBeCloseTo(6050,2);

   // 7. Extrato e relatórios devem refletir as transações lançadas neste fluxo.
   const extratoR=await api.get(`/api/relatorios/extrato?dataInicio=${hoje}&dataFim=${hoje}`);expect(extratoR.status()).toBe(200);
   const extrato=await extratoR.json();
   for(const id of transacoes)expect(extrato.lancamentos.some((x:any)=>x.id===id)).toBe(true);
   const movimentacoesR=await api.get(`/api/relatorios/movimentacoes-por-conta?dataInicio=${hoje}&dataFim=${hoje}`);expect(movimentacoesR.status()).toBe(200);
   const movimentacoes=await movimentacoesR.json();
   expect(movimentacoes.contas.some((x:any)=>x.contaId===principal.id)).toBe(true);
   // O relatório agrupa transações de receita/despesa; transferências e resgates alteram saldos, mas não são transações neste contrato.
   expect(movimentacoes.contas.some((x:any)=>x.contaId===reserva.id)).toBe(false);
  }finally{
   // Transações comuns podem ser removidas; transferência, investimento, resgate e compra/fatura são históricos append-only.
   for(const id of transacoes){const r=await api.delete(`/api/transacoes/${id}`);expect([200,204,404]).toContain(r.status());}
   await inativar(api,contaPrincipalId);await inativar(api,contaReservaId);
   await api.close();
  }
 });
});
