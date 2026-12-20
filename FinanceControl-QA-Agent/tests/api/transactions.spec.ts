import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type ContaResposta = { id: number; saldo: number; ativa: boolean };
type CategoriaResposta = { id: number; tipoCategoria: 'RECEITA' | 'DESPESA'; ativa: boolean };
type TransacaoResposta = {
  id: number;
  descricao: string;
  valor: number;
  tipoTransacao: 'RECEITA' | 'DESPESA';
  contaId: number;
  categoriaId: number;
};

const contaPayload = (suffix: string, saldo = 1000, ativa = true) => ({
  nome: `QA_TEST_TRANSACAO_CONTA_${suffix}`,
  nomeBanco: 'Banco QA',
  tipoConta: 'CONTA_CORRENTE',
  moeda: 'BRL',
  saldo,
  ativa,
});

const categoriaPayload = (suffix: string, tipoCategoria: 'RECEITA' | 'DESPESA') => ({
  nome: `QA_TEST_TRANSACAO_${tipoCategoria}_${suffix}`,
  descricao: 'Registro temporário da suíte de QA.',
  tipoCategoria,
  ativa: true,
});

async function criarConta(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string, saldo = 1000, ativa = true) {
  const response = await api.post('/api/contas', contaPayload(suffix, saldo, ativa));
  expect(response.status()).toBe(201);
  return await response.json() as ContaResposta;
}

async function criarCategoria(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string, tipo: 'RECEITA' | 'DESPESA') {
  const response = await api.post('/api/categorias', categoriaPayload(suffix, tipo));
  expect(response.status()).toBe(201);
  return await response.json() as CategoriaResposta;
}

function transacaoPayload(contaId: number, categoriaId: number, tipoTransacao: 'RECEITA' | 'DESPESA', valor: number, descricao: string) {
  return {
    descricao,
    valor,
    data: '2026-12-20',
    tipoTransacao,
    contaId,
    categoriaId,
  };
}

async function consultarSaldo(api: Awaited<ReturnType<typeof loginAdmin>>, contaId: number) {
  const response = await api.get(`/api/contas/${contaId}`);
  expect(response.status()).toBe(200);
  return Number((await response.json() as ContaResposta).saldo);
}

test.describe('Transações - CRUD, saldo, validações e isolamento', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('receita, despesa, edição e exclusão atualizam o saldo corretamente', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    let receitaCategoriaId: number | undefined;
    let despesaCategoriaId: number | undefined;
    const transacaoIds: number[] = [];

    try {
      const sufixo = `${Date.now()}`;
      const conta = await criarConta(api, sufixo, 1000);
      contaId = conta.id;
      const receitaCategoria = await criarCategoria(api, sufixo, 'RECEITA');
      receitaCategoriaId = receitaCategoria.id;
      const despesaCategoria = await criarCategoria(api, sufixo, 'DESPESA');
      despesaCategoriaId = despesaCategoria.id;

      const receitaResponse = await api.post('/api/transacoes',
        transacaoPayload(conta.id, receitaCategoria.id, 'RECEITA', 200, `QA_TEST_RECEITA_${sufixo}`));
      expect(receitaResponse.status()).toBe(201);
      const receita = await receitaResponse.json() as TransacaoResposta;
      transacaoIds.push(receita.id);
      expect(receita.tipoTransacao).toBe('RECEITA');
      expect(await consultarSaldo(api, conta.id)).toBe(1200);

      const despesaResponse = await api.post('/api/transacoes',
        transacaoPayload(conta.id, despesaCategoria.id, 'DESPESA', 50, `QA_TEST_DESPESA_${sufixo}`));
      expect(despesaResponse.status()).toBe(201);
      const despesa = await despesaResponse.json() as TransacaoResposta;
      transacaoIds.push(despesa.id);
      expect(await consultarSaldo(api, conta.id)).toBe(1150);

      const atualizacao = await api.put(`/api/transacoes/${receita.id}`,
        transacaoPayload(conta.id, receitaCategoria.id, 'RECEITA', 300, `QA_TEST_RECEITA_EDITADA_${sufixo}`));
      expect(atualizacao.status()).toBe(200);
      expect((await atualizacao.json() as TransacaoResposta).valor).toBe(300);
      expect(await consultarSaldo(api, conta.id)).toBe(1250);

      const exclusaoDespesa = await api.delete(`/api/transacoes/${despesa.id}`);
      expect(exclusaoDespesa.status()).toBe(204);
      transacaoIds.splice(transacaoIds.indexOf(despesa.id), 1);
      expect(await consultarSaldo(api, conta.id)).toBe(1300);

      const exclusaoReceita = await api.delete(`/api/transacoes/${receita.id}`);
      expect(exclusaoReceita.status()).toBe(204);
      transacaoIds.splice(transacaoIds.indexOf(receita.id), 1);
      expect(await consultarSaldo(api, conta.id)).toBe(1000);
      expect((await api.get(`/api/transacoes/${receita.id}`)).status()).toBe(404);
    } finally {
      for (const id of transacaoIds) await api.delete(`/api/transacoes/${id}`);
      if (despesaCategoriaId !== undefined) await api.delete(`/api/categorias/${despesaCategoriaId}`);
      if (receitaCategoriaId !== undefined) await api.delete(`/api/categorias/${receitaCategoriaId}`);
      if (contaId !== undefined) await api.delete(`/api/contas/${contaId}`);
      await api.close();
    }
  });

  test('rejeita valor inválido, categoria incompatível e despesa que deixaria saldo negativo', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    let receitaCategoriaId: number | undefined;
    let despesaCategoriaId: number | undefined;

    try {
      const sufixo = `${Date.now()}`;
      const conta = await criarConta(api, sufixo, 100);
      contaId = conta.id;
      const receitaCategoria = await criarCategoria(api, sufixo, 'RECEITA');
      receitaCategoriaId = receitaCategoria.id;
      const despesaCategoria = await criarCategoria(api, sufixo, 'DESPESA');
      despesaCategoriaId = despesaCategoria.id;

      const valorNegativo = await api.post('/api/transacoes',
        transacaoPayload(conta.id, despesaCategoria.id, 'DESPESA', -10, `QA_TEST_VALOR_NEGATIVO_${sufixo}`));
      expect([400, 422]).toContain(valorNegativo.status());

      const categoriaIncompativel = await api.post('/api/transacoes',
        transacaoPayload(conta.id, receitaCategoria.id, 'DESPESA', 10, `QA_TEST_CATEGORIA_INCOMPATIVEL_${sufixo}`));
      expect([400, 422]).toContain(categoriaIncompativel.status());

      const saldoInsuficiente = await api.post('/api/transacoes',
        transacaoPayload(conta.id, despesaCategoria.id, 'DESPESA', 101, `QA_TEST_SALDO_INSUFICIENTE_${sufixo}`));
      expect([400, 422]).toContain(saldoInsuficiente.status());
      expect(await consultarSaldo(api, conta.id)).toBe(100);
    } finally {
      if (despesaCategoriaId !== undefined) await api.delete(`/api/categorias/${despesaCategoriaId}`);
      if (receitaCategoriaId !== undefined) await api.delete(`/api/categorias/${receitaCategoriaId}`);
      if (contaId !== undefined) await api.delete(`/api/contas/${contaId}`);
      await api.close();
    }
  });

  test('USER cria transação própria e ADMIN não deve consultá-la', async () => {
    const user = await loginUser();
    const admin = await loginAdmin();
    let contaId: number | undefined;
    let categoriaId: number | undefined;
    let transacaoId: number | undefined;

    try {
      const sufixo = `${Date.now()}`;
      const conta = await criarConta(user, sufixo, 500);
      contaId = conta.id;
      const categoria = await criarCategoria(user, sufixo, 'RECEITA');
      categoriaId = categoria.id;

      const criadaResponse = await user.post('/api/transacoes',
        transacaoPayload(conta.id, categoria.id, 'RECEITA', 75, `QA_TEST_USER_TRANSACAO_${sufixo}`));
      expect(criadaResponse.status()).toBe(201);
      const criada = await criadaResponse.json() as TransacaoResposta;
      transacaoId = criada.id;

      expect((await user.get(`/api/transacoes/${criada.id}`)).status()).toBe(200);
      expect([403, 404]).toContain((await admin.get(`/api/transacoes/${criada.id}`)).status());
      const listaAdmin = await admin.get('/api/transacoes');
      expect(listaAdmin.status()).toBe(200);
      const transacoesAdmin = await listaAdmin.json() as TransacaoResposta[];
      expect(transacoesAdmin.some(item => item.id === criada.id)).toBe(false);
    } finally {
      if (transacaoId !== undefined) await user.delete(`/api/transacoes/${transacaoId}`);
      if (categoriaId !== undefined) await user.delete(`/api/categorias/${categoriaId}`);
      if (contaId !== undefined) await user.delete(`/api/contas/${contaId}`);
      await Promise.all([user.close(), admin.close()]);
    }
  });

  test('valida payload obrigatório e IDs de transação inexistentes', async () => {
    const api = await loginAdmin();
    try {
      const invalida = await api.post('/api/transacoes', {});
      expect([400, 422]).toContain(invalida.status());
      expect((await api.get('/api/transacoes/2147483000')).status()).toBe(404);
      expect((await api.put('/api/transacoes/2147483000', {})).status()).toBe(400);
    } finally {
      await api.close();
    }
  });
});
