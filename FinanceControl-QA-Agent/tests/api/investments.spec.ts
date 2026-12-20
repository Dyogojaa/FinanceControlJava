import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type ApiClient = Awaited<ReturnType<typeof loginAdmin>>;
type ContaResposta = { id: number; saldo: number; ativa: boolean; moeda: string };
type InvestimentoResposta = {
  id: number;
  nome: string;
  valorAplicado: number;
  moeda: string;
  contaOrigemId: number;
};
type ResgateResposta = {
  id: number;
  investimentoId: number;
  contaDestinoId: number;
  valor: number;
};

const hoje = '2026-12-20';
const amanha = '2026-12-21';

const contaPayload = (suffix: string, saldo: number, moeda = 'BRL', ativa = true) => ({
  nome: `QA_TEST_INVEST_${suffix}`,
  nomeBanco: 'Banco QA',
  tipoConta: 'CONTA_CORRENTE',
  moeda,
  saldo,
  ativa,
});

async function criarConta(api: ApiClient, suffix: string, saldo: number, moeda = 'BRL', ativa = true) {
  const response = await api.post('/api/contas', contaPayload(suffix, saldo, moeda, ativa));
  expect(response.status(), 'POST /api/contas deve criar a conta de teste').toBe(201);
  return await response.json() as ContaResposta;
}

async function consultarSaldo(api: ApiClient, contaId: number) {
  const response = await api.get(`/api/contas/${contaId}`);
  expect(response.status()).toBe(200);
  return Number((await response.json() as ContaResposta).saldo);
}

async function inativarConta(api: ApiClient, contaId?: number) {
  if (contaId === undefined) return;
  const response = await api.delete(`/api/contas/${contaId}`);
  expect([200, 204, 404]).toContain(response.status());
}

const investimentoPayload = (contaOrigemId: number, suffix: string, valorAplicado = 500, extra: Record<string, unknown> = {}) => ({
  nome: `QA_TEST_CDB_${suffix}`,
  nomeInstituicao: 'Banco QA',
  tipoInvestimento: 'CDB',
  indexador: 'CDI',
  taxaPercentual: 100,
  valorAplicado,
  moeda: 'BRL',
  dataAplicacao: hoje,
  dataVencimento: '2027-12-20',
  liquidezDiaria: true,
  contaOrigemId,
  ...extra,
});

const resgatePayload = (investimentoId: number, contaDestinoId: number, valor: number, extra: Record<string, unknown> = {}) => ({
  investimentoId,
  contaDestinoId,
  valor,
  dataResgate: hoje,
  descricao: 'Resgate de teste QA',
  ...extra,
});

async function criarInvestimento(api: ApiClient, contaOrigemId: number, suffix: string, valor = 500) {
  const response = await api.post('/api/investimentos', investimentoPayload(contaOrigemId, suffix, valor));
  expect(response.status(), 'POST /api/investimentos deve criar a aplicação').toBe(201);
  const investimento = await response.json() as InvestimentoResposta;
  expect(investimento.id).toBeTruthy();
  return investimento;
}

test.describe('Investimentos - aplicações, resgates, saldo e isolamento', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('aplica investimento, debita a conta e disponibiliza o registro na listagem', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;

    try {
      const sufixo = `${Date.now()}`;
      const conta = await criarConta(api, `APLICACAO_${sufixo}`, 2000);
      contaId = conta.id;

      const investimento = await criarInvestimento(api, conta.id, sufixo, 750);
      expect(investimento.valorAplicado).toBe(750);
      expect(investimento.contaOrigemId).toBe(conta.id);
      expect(investimento.moeda).toBe('BRL');
      expect(await consultarSaldo(api, conta.id)).toBe(1250);

      const listaResponse = await api.get('/api/investimentos');
      expect(listaResponse.status()).toBe(200);
      const lista = await listaResponse.json() as InvestimentoResposta[];
      expect(lista.some(item => item.id === investimento.id)).toBe(true);
    } finally {
      // A API não oferece exclusão de investimentos. A conta é inativada e o histórico é preservado.
      await inativarConta(api, contaId);
      await api.close();
    }
  });

  test('realiza resgate parcial e total, credita a conta e mantém histórico', async () => {
    const api = await loginAdmin();
    let origemId: number | undefined;
    let destinoId: number | undefined;

    try {
      const sufixo = `${Date.now()}`;
      const origem = await criarConta(api, `RESGATE_ORIGEM_${sufixo}`, 1500);
      origemId = origem.id;
      const destino = await criarConta(api, `RESGATE_DESTINO_${sufixo}`, 100);
      destinoId = destino.id;
      const investimento = await criarInvestimento(api, origem.id, sufixo, 600);
      expect(await consultarSaldo(api, origem.id)).toBe(900);

      const parcialResponse = await api.post('/api/investimentos/resgates',
        resgatePayload(investimento.id, destino.id, 200));
      expect(parcialResponse.status()).toBe(201);
      const parcial = await parcialResponse.json() as ResgateResposta;
      expect(parcial.investimentoId).toBe(investimento.id);
      expect(parcial.contaDestinoId).toBe(destino.id);
      expect(parcial.valor).toBe(200);
      expect(await consultarSaldo(api, destino.id)).toBe(300);

      // Após o resgate parcial de 200, restam exatamente 400 disponíveis.
      const acimaDoDisponivel = await api.post('/api/investimentos/resgates',
        resgatePayload(investimento.id, destino.id, 401));
      expect([400, 422]).toContain(acimaDoDisponivel.status());
      expect(await consultarSaldo(api, destino.id)).toBe(300);

      const totalResponse = await api.post('/api/investimentos/resgates',
        resgatePayload(investimento.id, destino.id, 400));
      expect(totalResponse.status()).toBe(201);
      const total = await totalResponse.json() as ResgateResposta;
      expect(total.valor).toBe(400);
      expect(await consultarSaldo(api, destino.id)).toBe(700);

      const historicoResponse = await api.get(`/api/investimentos/${investimento.id}/resgates`);
      expect(historicoResponse.status()).toBe(200);
      const historico = await historicoResponse.json() as ResgateResposta[];
      expect(historico.filter(item => item.investimentoId === investimento.id)).toHaveLength(2);
      expect(historico.reduce((soma, item) => soma + Number(item.valor), 0)).toBe(600);
    } finally {
      await inativarConta(api, origemId);
      await inativarConta(api, destinoId);
      await api.close();
    }
  });

  test('rejeita aplicações inválidas sem alterar o saldo da conta', async () => {
    const api = await loginAdmin();
    const ids: number[] = [];

    try {
      const sufixo = `${Date.now()}`;
      const conta = await criarConta(api, `VALIDACAO_${sufixo}`, 300);
      ids.push(conta.id);
      const inativa = await criarConta(api, `INATIVA_${sufixo}`, 300, 'BRL', false);
      ids.push(inativa.id);
      const eur = await criarConta(api, `EUR_${sufixo}`, 300, 'EUR');
      ids.push(eur.id);

      const casos = [
        investimentoPayload(conta.id, `ZERO_${sufixo}`, 0),
        investimentoPayload(conta.id, `NEGATIVO_${sufixo}`, -10),
        investimentoPayload(conta.id, `SEM_SALDO_${sufixo}`, 301),
        investimentoPayload(inativa.id, `CONTA_INATIVA_${sufixo}`, 50),
        investimentoPayload(eur.id, `MOEDA_DIFERENTE_${sufixo}`, 50),
        investimentoPayload(conta.id, `VENCIMENTO_INVALIDO_${sufixo}`, 50, { dataVencimento: hoje }),
        investimentoPayload(conta.id, `DATA_FUTURA_${sufixo}`, 50, { dataAplicacao: amanha }),
      ];

      for (const payload of casos) {
        const response = await api.post('/api/investimentos', payload);
        expect([400, 422], `Aplicação inválida deve ser rejeitada: ${payload.nome}`).toContain(response.status());
      }

      expect(await consultarSaldo(api, conta.id)).toBe(300);
      expect(await consultarSaldo(api, inativa.id)).toBe(300);
      expect(await consultarSaldo(api, eur.id)).toBe(300);
    } finally {
      for (const id of ids) await inativarConta(api, id);
      await api.close();
    }
  });

  test('rejeita resgates inválidos sem creditar a conta de destino', async () => {
    const api = await loginAdmin();
    const ids: number[] = [];

    try {
      const sufixo = `${Date.now()}`;
      const origem = await criarConta(api, `RESGATE_VALID_ORIGEM_${sufixo}`, 1000);
      ids.push(origem.id);
      const destino = await criarConta(api, `RESGATE_VALID_DESTINO_${sufixo}`, 100);
      ids.push(destino.id);
      const inativa = await criarConta(api, `RESGATE_VALID_INATIVA_${sufixo}`, 100, 'BRL', false);
      ids.push(inativa.id);
      const eur = await criarConta(api, `RESGATE_VALID_EUR_${sufixo}`, 100, 'EUR');
      ids.push(eur.id);
      const investimento = await criarInvestimento(api, origem.id, sufixo, 400);
      expect(await consultarSaldo(api, origem.id)).toBe(600);

      const casos = [
        resgatePayload(investimento.id, destino.id, 0),
        resgatePayload(investimento.id, destino.id, -1),
        resgatePayload(investimento.id, destino.id, 401),
        resgatePayload(investimento.id, inativa.id, 10),
        resgatePayload(investimento.id, eur.id, 10),
        resgatePayload(investimento.id, destino.id, 10, { dataResgate: '2026-12-19' }),
      ];

      for (const payload of casos) {
        const response = await api.post('/api/investimentos/resgates', payload);
        expect([400, 422], `Resgate inválido deve ser rejeitado: ${JSON.stringify(payload)}`).toContain(response.status());
      }

      expect(await consultarSaldo(api, destino.id)).toBe(100);
      const historicoResponse = await api.get(`/api/investimentos/${investimento.id}/resgates`);
      expect(historicoResponse.status()).toBe(200);
      expect(await historicoResponse.json()).toEqual([]);
    } finally {
      for (const id of ids) await inativarConta(api, id);
      await api.close();
    }
  });

  test('USER visualiza somente seus investimentos e resgates', async () => {
    const user = await loginUser();
    const admin = await loginAdmin();
    let contaId: number | undefined;

    try {
      const sufixo = `${Date.now()}`;
      const conta = await criarConta(user, `USER_${sufixo}`, 800);
      contaId = conta.id;
      const investimento = await criarInvestimento(user, conta.id, `USER_${sufixo}`, 300);

      const listaUserResponse = await user.get('/api/investimentos');
      expect(listaUserResponse.status()).toBe(200);
      const listaUser = await listaUserResponse.json() as InvestimentoResposta[];
      expect(listaUser.some(item => item.id === investimento.id)).toBe(true);

      const listaAdminResponse = await admin.get('/api/investimentos');
      expect(listaAdminResponse.status()).toBe(200);
      const listaAdmin = await listaAdminResponse.json() as InvestimentoResposta[];
      expect(listaAdmin.some(item => item.id === investimento.id)).toBe(false);

      const resgatesUser = await user.get(`/api/investimentos/${investimento.id}/resgates`);
      expect(resgatesUser.status()).toBe(200);
      expect(await resgatesUser.json()).toEqual([]);

      const resgatesAdmin = await admin.get(`/api/investimentos/${investimento.id}/resgates`);
      expect([400, 403, 404]).toContain(resgatesAdmin.status());
    } finally {
      await inativarConta(user, contaId);
      await Promise.all([user.close(), admin.close()]);
    }
  });

  test('rejeita payload incompleto e IDs inexistentes', async () => {
    const api = await loginAdmin();
    try {
      const investimentoInvalido = await api.post('/api/investimentos', {});
      expect([400, 422]).toContain(investimentoInvalido.status());

      const resgateInvalido = await api.post('/api/investimentos/resgates', {});
      expect([400, 422]).toContain(resgateInvalido.status());

      const investimentoInexistente = await api.get('/api/investimentos/2147483000/resgates');
      expect([400, 403, 404]).toContain(investimentoInexistente.status());
    } finally {
      await api.close();
    }
  });
});
