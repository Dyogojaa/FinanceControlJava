import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type ContaResposta = {
  id: number;
  nome?: string;
  nomeBanco?: string;
  tipoConta?: string;
  moeda?: string;
  saldo?: number;
  ativa?: boolean;
};

const contaPayload = (suffix: string) => ({
  nome: `QA_TEST_${suffix}`,
  nomeBanco: 'Banco QA',
  tipoConta: 'CONTA_CORRENTE',
  moeda: 'BRL',
  saldo: 1250.50,
  ativa: true,
});

async function criarConta(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string) {
  const response = await api.post('/api/contas', contaPayload(suffix));
  expect([200, 201], 'POST /api/contas deve criar a conta').toContain(response.status());
  const body = await response.json() as ContaResposta;
  expect(body.id, 'A API deve retornar o ID da conta criada').toBeTruthy();
  return body;
}

test.describe('Contas - CRUD e isolamento', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('ADMIN: cria, consulta, atualiza e exclui uma conta', async () => {
    const api = await loginAdmin();
    let contaId: number | undefined;

    try {
      const criada = await criarConta(api, `ADMIN_${Date.now()}`);
      contaId = criada.id;

      expect(criada.nome).toContain('QA_TEST_ADMIN_');
      expect(criada.moeda).toBe('BRL');

      const consulta = await api.get(`/api/contas/${contaId}`);
      expect(consulta.status()).toBe(200);
      const contaConsultada = await consulta.json() as ContaResposta;
      expect(contaConsultada.id).toBe(contaId);
      expect(contaConsultada.nome).toBe(criada.nome);

      const atualizacao = await api.put(`/api/contas/${contaId}`, {
        nome: `QA_TEST_ADMIN_ATUALIZADA_${Date.now()}`,
        nomeBanco: 'Banco QA Atualizado',
        tipoConta: 'CONTA_CORRENTE',
        moeda: 'BRL',
        saldo: 2000,
        ativa: true,
      });
      expect([200, 204], 'PUT /api/contas/{id} deve atualizar a conta').toContain(atualizacao.status());

      const aposAtualizacao = await api.get(`/api/contas/${contaId}`);
      expect(aposAtualizacao.status()).toBe(200);
      const contaAtualizada = await aposAtualizacao.json() as ContaResposta;
      expect(contaAtualizada.nome).toContain('QA_TEST_ADMIN_ATUALIZADA_');
      // Regra do FinanceControl: o saldo não é alterado pelo cadastro.
      // Ele é atualizado exclusivamente pelas movimentações financeiras.
      expect(contaAtualizada.saldo).toBe(1250.50);

      const exclusao = await api.delete(`/api/contas/${contaId}`);
      expect([200, 204], 'DELETE /api/contas/{id} deve excluir a conta').toContain(exclusao.status());
      contaId = undefined;

      // A exclusão de conta é lógica: o histórico é preservado e a conta fica inativa.
      const consultaInativada = await api.get(`/api/contas/${criada.id}`);
      expect(consultaInativada.status()).toBe(200);
      const contaInativada = await consultaInativada.json() as ContaResposta;
      expect(contaInativada.ativa).toBe(false);
    } finally {
      if (contaId !== undefined) {
        const limpeza = await api.delete(`/api/contas/${contaId}`);
        expect([200, 204, 404], 'Limpeza da conta criada pelo teste').toContain(limpeza.status());
      }
      await api.close();
    }
  });

  test('USER: cria conta própria e ADMIN não deve enxergá-la', async () => {
    const user = await loginUser();
    const admin = await loginAdmin();
    let contaId: number | undefined;

    try {
      const criada = await criarConta(user, `USER_${Date.now()}`);
      contaId = criada.id;

      const consultaUser = await user.get(`/api/contas/${contaId}`);
      expect(consultaUser.status()).toBe(200);

      const consultaAdmin = await admin.get(`/api/contas/${contaId}`);
      expect([403, 404], 'ADMIN não deve acessar conta pertencente ao USER').toContain(consultaAdmin.status());

      const listaAdmin = await admin.get('/api/contas');
      expect(listaAdmin.status()).toBe(200);
      const contasAdmin = await listaAdmin.json() as ContaResposta[];
      expect(contasAdmin.some(conta => conta.id === contaId)).toBe(false);
    } finally {
      if (contaId !== undefined) {
        const limpeza = await user.delete(`/api/contas/${contaId}`);
        expect([200, 204, 404], 'Limpeza da conta criada pelo teste').toContain(limpeza.status());
      }
      await Promise.all([user.close(), admin.close()]);
    }
  });

  test('validações: rejeita conta sem campos obrigatórios e ID inexistente', async () => {
    const api = await loginAdmin();
    try {
      const invalida = await api.post('/api/contas', {});
      expect([400, 422], 'Payload vazio deve ser rejeitado').toContain(invalida.status());

      const inexistente = await api.get('/api/contas/2147483000');
      expect([404, 400], 'Consulta de conta inexistente deve retornar erro').toContain(inexistente.status());
    } finally {
      await api.close();
    }
  });
});
