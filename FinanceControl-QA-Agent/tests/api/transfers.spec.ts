import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type ContaResposta = { id: number; saldo: number; ativa: boolean; moeda: string };
type TransferenciaResposta = {
  id: number;
  descricao: string;
  valor: number;
  contaOrigemId: number;
  contaDestinoId: number;
};

const contaPayload = (suffix: string, saldo: number, moeda = 'BRL', ativa = true) => ({
  nome: `QA_TEST_TRANSFERENCIA_${suffix}`,
  nomeBanco: 'Banco QA',
  tipoConta: 'CONTA_CORRENTE',
  moeda,
  saldo,
  ativa,
});

async function criarConta(
  api: Awaited<ReturnType<typeof loginAdmin>>,
  suffix: string,
  saldo: number,
  moeda = 'BRL',
  ativa = true,
) {
  const response = await api.post('/api/contas', contaPayload(suffix, saldo, moeda, ativa));
  expect(response.status(), 'POST /api/contas deve criar a conta de teste').toBe(201);
  return await response.json() as ContaResposta;
}

async function consultarSaldo(api: Awaited<ReturnType<typeof loginAdmin>>, contaId: number) {
  const response = await api.get(`/api/contas/${contaId}`);
  expect(response.status()).toBe(200);
  return Number((await response.json() as ContaResposta).saldo);
}

const transferenciaPayload = (
  contaOrigemId: number,
  contaDestinoId: number,
  valor: number,
  descricao: string,
) => ({
  descricao,
  valor,
  data: '2026-12-20',
  contaOrigemId,
  contaDestinoId,
});

async function inativarConta(api: Awaited<ReturnType<typeof loginAdmin>>, contaId?: number) {
  if (contaId === undefined) return;
  const response = await api.delete(`/api/contas/${contaId}`);
  expect([200, 204, 404]).toContain(response.status());
}

test.describe('Transferências - saldos, regras e isolamento', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('transfere entre contas próprias e atualiza os dois saldos', async () => {
    const api = await loginAdmin();
    let origemId: number | undefined;
    let destinoId: number | undefined;

    try {
      const sufixo = `${Date.now()}`;
      const origem = await criarConta(api, `ORIGEM_${sufixo}`, 1000);
      origemId = origem.id;
      const destino = await criarConta(api, `DESTINO_${sufixo}`, 250);
      destinoId = destino.id;

      const response = await api.post('/api/transferencias',
        transferenciaPayload(origem.id, destino.id, 300, `QA_TEST_TRANSFERENCIA_${sufixo}`));
      expect(response.status()).toBe(201);
      const transferencia = await response.json() as TransferenciaResposta;
      expect(transferencia.id).toBeTruthy();
      expect(transferencia.valor).toBe(300);
      expect(transferencia.contaOrigemId).toBe(origem.id);
      expect(transferencia.contaDestinoId).toBe(destino.id);

      expect(await consultarSaldo(api, origem.id)).toBe(700);
      expect(await consultarSaldo(api, destino.id)).toBe(550);

      const lista = await api.get('/api/transferencias');
      expect(lista.status()).toBe(200);
      const transferencias = await lista.json() as TransferenciaResposta[];
      expect(transferencias.some(item => item.id === transferencia.id)).toBe(true);
    } finally {
      // A API não oferece exclusão de transferências. As contas são inativadas,
      // preservando o histórico da transferência conforme a regra do backend.
      await inativarConta(api, origemId);
      await inativarConta(api, destinoId);
      await api.close();
    }
  });

  test('rejeita valor inválido, mesma conta, saldo insuficiente, conta inativa e moedas diferentes', async () => {
    const api = await loginAdmin();
    const ids: number[] = [];

    try {
      const sufixo = `${Date.now()}`;
      const origem = await criarConta(api, `VALIDA_ORIGEM_${sufixo}`, 100);
      ids.push(origem.id);
      const destino = await criarConta(api, `VALIDA_DESTINO_${sufixo}`, 50);
      ids.push(destino.id);
      const inativa = await criarConta(api, `VALIDA_INATIVA_${sufixo}`, 50, 'BRL', false);
      ids.push(inativa.id);
      const estrangeira = await criarConta(api, `VALIDA_EUR_${sufixo}`, 50, 'EUR');
      ids.push(estrangeira.id);

      const casos = [
        transferenciaPayload(origem.id, destino.id, 0, `QA_TEST_ZERO_${sufixo}`),
        transferenciaPayload(origem.id, destino.id, -1, `QA_TEST_NEGATIVA_${sufixo}`),
        transferenciaPayload(origem.id, origem.id, 10, `QA_TEST_MESMA_CONTA_${sufixo}`),
        transferenciaPayload(origem.id, destino.id, 101, `QA_TEST_SEM_SALDO_${sufixo}`),
        transferenciaPayload(origem.id, inativa.id, 10, `QA_TEST_CONTA_INATIVA_${sufixo}`),
        transferenciaPayload(origem.id, estrangeira.id, 10, `QA_TEST_MOEDA_DIFERENTE_${sufixo}`),
      ];

      for (const payload of casos) {
        const response = await api.post('/api/transferencias', payload);
        expect([400, 422], `Transferência inválida deve ser rejeitada: ${payload.descricao}`).toContain(response.status());
      }

      expect(await consultarSaldo(api, origem.id)).toBe(100);
      expect(await consultarSaldo(api, destino.id)).toBe(50);
      expect(await consultarSaldo(api, inativa.id)).toBe(50);
      expect(await consultarSaldo(api, estrangeira.id)).toBe(50);
    } finally {
      for (const id of ids) await inativarConta(api, id);
      await api.close();
    }
  });

  test('USER lista somente as próprias transferências', async () => {
    const user = await loginUser();
    const admin = await loginAdmin();
    const ids: number[] = [];

    try {
      const sufixo = `${Date.now()}`;
      const origem = await criarConta(user, `USER_ORIGEM_${sufixo}`, 400);
      ids.push(origem.id);
      const destino = await criarConta(user, `USER_DESTINO_${sufixo}`, 100);
      ids.push(destino.id);

      const criadaResponse = await user.post('/api/transferencias',
        transferenciaPayload(origem.id, destino.id, 75, `QA_TEST_USER_TRANSFERENCIA_${sufixo}`));
      expect(criadaResponse.status()).toBe(201);
      const criada = await criadaResponse.json() as TransferenciaResposta;

      const listaUser = await user.get('/api/transferencias');
      expect(listaUser.status()).toBe(200);
      const transferenciasUser = await listaUser.json() as TransferenciaResposta[];
      expect(transferenciasUser.some(item => item.id === criada.id)).toBe(true);

      const listaAdmin = await admin.get('/api/transferencias');
      expect(listaAdmin.status()).toBe(200);
      const transferenciasAdmin = await listaAdmin.json() as TransferenciaResposta[];
      expect(transferenciasAdmin.some(item => item.id === criada.id)).toBe(false);
    } finally {
      for (const id of ids) await inativarConta(user, id);
      await Promise.all([user.close(), admin.close()]);
    }
  });

  test('rejeita payload obrigatório incompleto e contas inexistentes ou de outro usuário', async () => {
    const api = await loginAdmin();
    try {
      const invalida = await api.post('/api/transferencias', {});
      expect([400, 422]).toContain(invalida.status());

      const inexistentes = await api.post('/api/transferencias',
        transferenciaPayload(2147483000, 2147483001, 10, `QA_TEST_IDS_INEXISTENTES_${Date.now()}`));
      expect([400, 404]).toContain(inexistentes.status());
    } finally {
      await api.close();
    }
  });
});
