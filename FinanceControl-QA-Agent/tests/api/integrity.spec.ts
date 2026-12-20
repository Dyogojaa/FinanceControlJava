import { test, expect } from '@playwright/test';
import { loginAdmin } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type Conta = { id: number; saldo: number; ativa: boolean };
type Categoria = { id: number };
type Transacao = { id: number; valor: number };

const hoje = new Date().toISOString().slice(0, 10);
const amanha = (() => {
  const d = new Date();
  d.setUTCDate(d.getUTCDate() + 1);
  return d.toISOString().slice(0, 10);
})();

async function criarConta(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string, saldo: number) {
  const r = await api.post('/api/contas', {
    nome: `QA_INTEGRIDADE_CONTA_${suffix}`,
    nomeBanco: 'Banco QA Integridade',
    tipoConta: 'CONTA_CORRENTE',
    moeda: 'BRL',
    saldo,
    ativa: true,
  });
  expect(r.status()).toBe(201);
  return await r.json() as Conta;
}

async function criarCategoria(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string, tipoCategoria: 'RECEITA' | 'DESPESA') {
  const r = await api.post('/api/categorias', {
    nome: `QA_INTEGRIDADE_${tipoCategoria}_${suffix}`,
    descricao: 'Categoria temporária para testes de integridade.',
    tipoCategoria,
    ativa: true,
  });
  expect(r.status()).toBe(201);
  return await r.json() as Categoria;
}

function payload(contaId: number, categoriaId: number, tipoTransacao: 'RECEITA' | 'DESPESA', valor: number, descricao: string, data = hoje) {
  return { descricao, valor, data, tipoTransacao, contaId, categoriaId };
}

async function saldo(api: Awaited<ReturnType<typeof loginAdmin>>, id: number) {
  const r = await api.get(`/api/contas/${id}`);
  expect(r.status()).toBe(200);
  return Number((await r.json() as Conta).saldo);
}

test.describe('Integridade financeira - precisão decimal e limites', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('preserva precisão de centavos em receitas, despesas e reversão de transações', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    const categoriaIds: number[] = [];
    const transacaoIds: number[] = [];
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 100);
      contaId = conta.id;
      const receita = await criarCategoria(api, suffix, 'RECEITA');
      categoriaIds.push(receita.id);
      const despesa = await criarCategoria(api, suffix, 'DESPESA');
      categoriaIds.push(despesa.id);

      const r = await api.post('/api/transacoes', payload(conta.id, receita.id, 'RECEITA', 0.10, `QA_PRECISAO_RECEITA_${suffix}`));
      expect(r.status()).toBe(201);
      const receitaCriada = await r.json() as Transacao;
      transacaoIds.push(receitaCriada.id);
      expect(Number(receitaCriada.valor)).toBeCloseTo(0.10, 2);
      expect(await saldo(api, conta.id)).toBeCloseTo(100.10, 2);

      const d = await api.post('/api/transacoes', payload(conta.id, despesa.id, 'DESPESA', 0.03, `QA_PRECISAO_DESPESA_${suffix}`));
      expect(d.status()).toBe(201);
      const despesaCriada = await d.json() as Transacao;
      transacaoIds.push(despesaCriada.id);
      expect(Number(despesaCriada.valor)).toBeCloseTo(0.03, 2);
      expect(await saldo(api, conta.id)).toBeCloseTo(100.07, 2);

      for (const id of [...transacaoIds].reverse()) {
        const deleted = await api.delete(`/api/transacoes/${id}`);
        expect(deleted.status()).toBe(204);
      }
      transacaoIds.length = 0;
      expect(await saldo(api, conta.id)).toBeCloseTo(100, 2);
    } finally {
      for (const id of transacaoIds) await api.delete(`/api/transacoes/${id}`);
      for (const id of categoriaIds) await api.delete(`/api/categorias/${id}`);
      if (contaId !== undefined) await api.delete(`/api/contas/${contaId}`);
      await api.close();
    }
  });

  test('rejeita zero, valores negativos e valores abaixo de um centavo sem alterar saldo', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    let categoriaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 250);
      contaId = conta.id;
      const categoria = await criarCategoria(api, suffix, 'DESPESA');
      categoriaId = categoria.id;

      for (const valor of [0, -0.01, 0.001]) {
        const response = await api.post('/api/transacoes', payload(
          conta.id, categoria.id, 'DESPESA', valor, `QA_VALOR_INVALIDO_${suffix}_${valor}`,
        ));
        expect([400, 422]).toContain(response.status());
      }
      expect(await saldo(api, conta.id)).toBeCloseTo(250, 2);
    } finally {
      if (categoriaId !== undefined) await api.delete(`/api/categorias/${categoriaId}`);
      if (contaId !== undefined) await api.delete(`/api/contas/${contaId}`);
      await api.close();
    }
  });

  test('rejeita aplicação com data futura sem debitar a conta nem criar investimento', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;
    try {
      const suffix = `${Date.now()}`;
      const conta = await criarConta(api, suffix, 1000);
      contaId = conta.id;
      const response = await api.post('/api/investimentos', {
        nome: `QA_DATA_FUTURA_${suffix}`,
        nomeInstituicao: 'Banco QA',
        tipoInvestimento: 'CDB',
        indexador: 'CDI',
        taxaPercentual: 100,
        valorAplicado: 250,
        moeda: 'BRL',
        dataAplicacao: amanha,
        dataVencimento: '2027-12-20',
        liquidezDiaria: true,
        contaOrigemId: conta.id,
      });
      expect([400, 422]).toContain(response.status());
      expect(await saldo(api, conta.id)).toBeCloseTo(1000, 2);
      const lista = await api.get('/api/investimentos');
      expect(lista.status()).toBe(200);
      const investimentos = await lista.json() as Array<{ nome: string }>;
      expect(investimentos.some(x => x.nome === `QA_DATA_FUTURA_${suffix}`)).toBe(false);
    } finally {
      if (contaId !== undefined) await api.delete(`/api/contas/${contaId}`);
      await api.close();
    }
  });
});
