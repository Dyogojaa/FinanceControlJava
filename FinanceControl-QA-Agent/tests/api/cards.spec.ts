import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type ApiClient = Awaited<ReturnType<typeof loginAdmin>>;
type ContaResposta = { id: number; saldo: number; ativa: boolean; moeda: string };
type CategoriaResposta = { id: number; nome: string; tipoCategoria: string; ativa: boolean };
type CartaoResposta = {
  id: number; nome: string; limite: number; limiteUtilizado: number;
  limiteDisponivel: number; ativo: boolean; contaPagamentoId: number;
};
type CompraResposta = {
  id: number; descricao: string; valorTotal: number; quantidadeParcelas: number;
  cartaoId: number; categoriaId: number;
};
type FaturaResposta = {
  id: number; cartaoId: number; mesReferencia: string; valorTotal: number;
  valorPago: number; valorAberto: number; status: string;
};

const hoje = new Date().toISOString().slice(0, 10);
const mesAtual = `${hoje.slice(0, 7)}-01`;

const contaPayload = (suffix: string, saldo: number) => ({
  nome: `QA_TEST_CARTAO_${suffix}`,
  nomeBanco: 'Banco QA',
  tipoConta: 'CONTA_CORRENTE',
  moeda: 'BRL',
  saldo,
  ativa: true,
});

async function criarConta(api: ApiClient, suffix: string, saldo = 3000) {
  const response = await api.post('/api/contas', contaPayload(suffix, saldo));
  expect(response.status(), 'Conta de pagamento deve ser criada').toBe(201);
  return await response.json() as ContaResposta;
}

async function consultarSaldo(api: ApiClient, contaId: number) {
  const response = await api.get(`/api/contas/${contaId}`);
  expect(response.status()).toBe(200);
  return Number((await response.json() as ContaResposta).saldo);
}

async function criarCategoriaDespesa(api: ApiClient, suffix: string) {
  const response = await api.post('/api/categorias', {
    nome: `QA_TEST_CARTAO_DESPESA_${suffix}`,
    descricao: 'Categoria para testes automatizados de cartão.',
    tipoCategoria: 'DESPESA',
    ativa: true,
  });
  expect(response.status(), 'Categoria de despesa deve ser criada').toBe(201);
  return await response.json() as CategoriaResposta;
}

async function criarCartao(api: ApiClient, contaPagamentoId: number, suffix: string, limite = 1000) {
  const response = await api.post('/api/cartoes', {
    nome: `QA_TEST_CARTAO_${suffix}`,
    banco: 'Banco QA',
    bandeira: 'Visa',
    ultimosQuatroDigitos: '1234',
    limite,
    diaFechamento: 31,
    diaVencimento: 10,
    contaPagamentoId,
  });
  expect(response.status(), 'Cartão deve ser cadastrado').toBe(201);
  return await response.json() as CartaoResposta;
}

const compraPayload = (cartaoId: number, categoriaId: number, descricao: string, valorTotal: number, quantidadeParcelas = 1) => ({
  descricao,
  valorTotal,
  dataCompra: hoje,
  quantidadeParcelas,
  cartaoId,
  categoriaId,
});

async function inativarConta(api: ApiClient, id?: number) {
  if (id === undefined) return;
  const response = await api.delete(`/api/contas/${id}`);
  expect([200, 204, 404]).toContain(response.status());
}

test.describe('Cartões - compras, limite, faturas, pagamentos e isolamento', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('cadastra e consulta cartão, registra compra sem debitar a conta e atualiza limite', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 2000);
      contaId = conta.id;
      const categoria = await criarCategoriaDespesa(api, suffix);
      const cartao = await criarCartao(api, conta.id, suffix, 1000);

      expect(cartao.ativo).toBe(true);
      expect(cartao.limite).toBe(1000);
      expect(cartao.limiteDisponivel).toBe(1000);
      expect(cartao.contaPagamentoId).toBe(conta.id);

      const consulta = await api.get(`/api/cartoes/${cartao.id}`);
      expect(consulta.status()).toBe(200);
      expect((await consulta.json() as CartaoResposta).nome).toBe(cartao.nome);

      const compraResponse = await api.post('/api/cartoes/compras',
        compraPayload(cartao.id, categoria.id, `Compra QA ${suffix}`, 250));
      expect(compraResponse.status()).toBe(201);
      const compra = await compraResponse.json() as CompraResposta;
      expect(compra.valorTotal).toBe(250);
      expect(compra.quantidadeParcelas).toBe(1);
      expect(await consultarSaldo(api, conta.id)).toBe(2000);

      const cartaoAtualizadoResponse = await api.get(`/api/cartoes/${cartao.id}`);
      const cartaoAtualizado = await cartaoAtualizadoResponse.json() as CartaoResposta;
      expect(cartaoAtualizado.limiteUtilizado).toBe(250);
      expect(cartaoAtualizado.limiteDisponivel).toBe(750);

      const comprasResponse = await api.get(`/api/cartoes/${cartao.id}/compras`);
      expect(comprasResponse.status()).toBe(200);
      const compras = await comprasResponse.json() as CompraResposta[];
      expect(compras.some(item => item.id === compra.id)).toBe(true);
    } finally {
      await inativarConta(api, contaId);
      await api.close();
    }
  });

  test('distribui compra parcelada entre faturas e mantém limite comprometido total', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix);
      contaId = conta.id;
      const categoria = await criarCategoriaDespesa(api, suffix);
      const cartao = await criarCartao(api, conta.id, suffix, 1000);

      const compraResponse = await api.post('/api/cartoes/compras',
        compraPayload(cartao.id, categoria.id, `Compra parcelada QA ${suffix}`, 300, 3));
      expect(compraResponse.status()).toBe(201);

      const faturasResponse = await api.get(`/api/cartoes/${cartao.id}/faturas`);
      expect(faturasResponse.status()).toBe(200);
      const faturas = await faturasResponse.json() as FaturaResposta[];
      expect(faturas).toHaveLength(3);
      expect(faturas.reduce((total, fatura) => total + Number(fatura.valorTotal), 0)).toBe(300);
      expect(faturas.every(fatura => Number(fatura.valorTotal) === 100)).toBe(true);

      const cartaoResponse = await api.get(`/api/cartoes/${cartao.id}`);
      const atualizado = await cartaoResponse.json() as CartaoResposta;
      expect(atualizado.limiteUtilizado).toBe(300);
      expect(atualizado.limiteDisponivel).toBe(700);
    } finally {
      await inativarConta(api, contaId);
      await api.close();
    }
  });

  test('rejeita compra inválida, compra acima do limite e categoria inválida', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 1500);
      contaId = conta.id;
      const categoria = await criarCategoriaDespesa(api, suffix);
      const cartao = await criarCartao(api, conta.id, suffix, 500);

      const zero = await api.post('/api/cartoes/compras', compraPayload(cartao.id, categoria.id, 'Compra zero', 0));
      expect([400, 422]).toContain(zero.status());
      const negativa = await api.post('/api/cartoes/compras', compraPayload(cartao.id, categoria.id, 'Compra negativa', -10));
      expect([400, 422]).toContain(negativa.status());
      const parcelasInvalidas = await api.post('/api/cartoes/compras', compraPayload(cartao.id, categoria.id, 'Parcelas inválidas', 100, 49));
      expect([400, 422]).toContain(parcelasInvalidas.status());
      const categoriaInexistente = await api.post('/api/cartoes/compras', compraPayload(cartao.id, 2147483000, 'Categoria inexistente', 100));
      expect([400, 404]).toContain(categoriaInexistente.status());

      const compraValida = await api.post('/api/cartoes/compras', compraPayload(cartao.id, categoria.id, 'Compra dentro do limite', 400));
      expect(compraValida.status()).toBe(201);
      const acimaLimite = await api.post('/api/cartoes/compras', compraPayload(cartao.id, categoria.id, 'Compra acima do limite', 101));
      expect([400, 422]).toContain(acimaLimite.status());

      const cartaoResponse = await api.get(`/api/cartoes/${cartao.id}`);
      const atualizado = await cartaoResponse.json() as CartaoResposta;
      expect(atualizado.limiteUtilizado).toBe(400);
      expect(atualizado.limiteDisponivel).toBe(100);
      expect(await consultarSaldo(api, conta.id)).toBe(1500);
    } finally {
      await inativarConta(api, contaId);
      await api.close();
    }
  });

  test('fecha fatura e realiza pagamento integral debitando a conta somente no pagamento', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 2000);
      contaId = conta.id;
      const categoria = await criarCategoriaDespesa(api, suffix);
      const cartao = await criarCartao(api, conta.id, suffix, 1000);

      const compra = await api.post('/api/cartoes/compras',
        compraPayload(cartao.id, categoria.id, `Compra para pagamento QA ${suffix}`, 250));
      expect(compra.status()).toBe(201);
      expect(await consultarSaldo(api, conta.id)).toBe(2000);

      const faturasResponse = await api.get(`/api/cartoes/${cartao.id}/faturas`);
      const faturas = await faturasResponse.json() as FaturaResposta[];
      const fatura = faturas.find(item => item.mesReferencia.slice(0, 7) === hoje.slice(0, 7));
      expect(fatura, 'Fatura do mês da compra deve existir').toBeTruthy();
      expect(fatura!.valorTotal).toBe(250);

      const fechamento = await api.post(`/api/cartoes/${cartao.id}/faturas/${mesAtual}/fechar`);
      expect(fechamento.status()).toBe(200);
      expect((await fechamento.json() as FaturaResposta).status).toBe('FECHADA');

      const pagamento = await api.post(`/api/cartoes/faturas/${fatura!.id}/pagamentos`, {
        valor: 250,
        dataPagamento: hoje,
        contaId: conta.id,
      });
      expect(pagamento.status()).toBe(200);
      const faturaPaga = await pagamento.json() as FaturaResposta;
      expect(faturaPaga.status).toBe('PAGA');
      expect(faturaPaga.valorPago).toBe(250);
      expect(faturaPaga.valorAberto).toBe(0);
      expect(await consultarSaldo(api, conta.id)).toBe(1750);

      const pagamentoDuplicado = await api.post(`/api/cartoes/faturas/${fatura!.id}/pagamentos`, {
        valor: 250,
        dataPagamento: hoje,
        contaId: conta.id,
      });
      expect([400, 422]).toContain(pagamentoDuplicado.status());
      expect(await consultarSaldo(api, conta.id)).toBe(1750);
    } finally {
      await inativarConta(api, contaId);
      await api.close();
    }
  });

  test('rejeita pagamento parcial, valor incorreto e saldo insuficiente sem debitar a conta', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 1000);
      contaId = conta.id;
      const categoria = await criarCategoriaDespesa(api, suffix);
      const cartao = await criarCartao(api, conta.id, suffix, 1000);
      const compra = await api.post('/api/cartoes/compras',
        compraPayload(cartao.id, categoria.id, `Compra validação pagamento ${suffix}`, 300));
      expect(compra.status()).toBe(201);

      const faturasResponse = await api.get(`/api/cartoes/${cartao.id}/faturas`);
      const faturas = await faturasResponse.json() as FaturaResposta[];
      const fatura = faturas[0];
      expect(fatura).toBeTruthy();
      const fechar = await api.post(`/api/cartoes/${cartao.id}/faturas/${fatura.mesReferencia}/fechar`);
      expect(fechar.status()).toBe(200);

      const parcial = await api.post(`/api/cartoes/faturas/${fatura.id}/pagamentos`, {
        valor: 100, dataPagamento: hoje, contaId: conta.id,
      });
      expect([400, 422]).toContain(parcial.status());
      const excedente = await api.post(`/api/cartoes/faturas/${fatura.id}/pagamentos`, {
        valor: 301, dataPagamento: hoje, contaId: conta.id,
      });
      expect([400, 422]).toContain(excedente.status());
      expect(await consultarSaldo(api, conta.id)).toBe(1000);

      // O pagamento é integral; conta com saldo insuficiente não pode quitar a fatura.
      const contaSemSaldo = await criarConta(api, `SEM_SALDO_${suffix}`, 100);
      const insuficiente = await api.post(`/api/cartoes/faturas/${fatura.id}/pagamentos`, {
        valor: 300, dataPagamento: hoje, contaId: contaSemSaldo.id,
      });
      expect([400, 422]).toContain(insuficiente.status());
      expect(await consultarSaldo(api, contaSemSaldo.id)).toBe(100);
      expect(await consultarSaldo(api, conta.id)).toBe(1000);
      await inativarConta(api, contaSemSaldo.id);
    } finally {
      await inativarConta(api, contaId);
      await api.close();
    }
  });

  test('USER visualiza somente seus cartões, compras e faturas', async () => {
    const user = await loginUser();
    const admin = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(user, suffix);
      contaId = conta.id;
      const categoria = await criarCategoriaDespesa(user, suffix);
      const cartao = await criarCartao(user, conta.id, suffix);
      const compra = await user.post('/api/cartoes/compras',
        compraPayload(cartao.id, categoria.id, `Compra isolada QA ${suffix}`, 100));
      expect(compra.status()).toBe(201);

      const cartaoUser = await user.get(`/api/cartoes/${cartao.id}`);
      expect(cartaoUser.status()).toBe(200);
      const cartaoAdmin = await admin.get(`/api/cartoes/${cartao.id}`);
      expect([400, 403, 404]).toContain(cartaoAdmin.status());

      const listaAdmin = await admin.get('/api/cartoes');
      expect(listaAdmin.status()).toBe(200);
      const cartoesAdmin = await listaAdmin.json() as CartaoResposta[];
      expect(cartoesAdmin.some(item => item.id === cartao.id)).toBe(false);

      const comprasAdmin = await admin.get(`/api/cartoes/${cartao.id}/compras`);
      expect([400, 403, 404]).toContain(comprasAdmin.status());
      const faturasAdmin = await admin.get(`/api/cartoes/${cartao.id}/faturas`);
      expect([400, 403, 404]).toContain(faturasAdmin.status());
      const extratoAdmin = await admin.get(`/api/cartoes/${cartao.id}/extrato`);
      expect([400, 403, 404]).toContain(extratoAdmin.status());
    } finally {
      await inativarConta(user, contaId);
      await Promise.all([user.close(), admin.close()]);
    }
  });
});
