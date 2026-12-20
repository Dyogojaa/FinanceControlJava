import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

type CategoriaResposta = {
  id: number;
  nome: string;
  descricao?: string;
  tipoCategoria: 'RECEITA' | 'DESPESA';
  ativa: boolean;
};

const categoriaPayload = (suffix: string) => ({
  nome: `QA_TEST_${suffix}`,
  descricao: 'Categoria criada automaticamente pela suíte de QA.',
  tipoCategoria: 'DESPESA',
  ativa: true,
});

async function criarCategoria(api: Awaited<ReturnType<typeof loginAdmin>>, suffix: string) {
  const response = await api.post('/api/categorias', categoriaPayload(suffix));
  expect(response.status(), 'POST /api/categorias deve criar a categoria').toBe(201);
  const body = await response.json() as CategoriaResposta;
  expect(body.id).toBeTruthy();
  return body;
}

test.describe('Categorias - CRUD, validação e isolamento', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('ADMIN: cria, consulta, atualiza e exclui categoria', async () => {
    const api = await loginAdmin();
    let categoriaId: number | undefined;

    try {
      const criada = await criarCategoria(api, `ADMIN_${Date.now()}`);
      categoriaId = criada.id;
      expect(criada.tipoCategoria).toBe('DESPESA');
      expect(criada.ativa).toBe(true);

      const consulta = await api.get(`/api/categorias/${categoriaId}`);
      expect(consulta.status()).toBe(200);
      expect((await consulta.json() as CategoriaResposta).nome).toBe(criada.nome);

      const nomeAtualizado = `QA_TEST_ADMIN_ATUALIZADA_${Date.now()}`;
      const atualizacao = await api.put(`/api/categorias/${categoriaId}`, {
        nome: nomeAtualizado,
        descricao: 'Descrição atualizada pelo teste.',
        tipoCategoria: 'DESPESA',
        ativa: true,
      });
      expect(atualizacao.status()).toBe(200);
      expect((await atualizacao.json() as CategoriaResposta).nome).toBe(nomeAtualizado);

      const exclusao = await api.delete(`/api/categorias/${categoriaId}`);
      expect(exclusao.status()).toBe(204);
      categoriaId = undefined;

      const consultaExcluida = await api.get(`/api/categorias/${criada.id}`);
      expect(consultaExcluida.status()).toBe(404);
    } finally {
      if (categoriaId !== undefined) {
        const limpeza = await api.delete(`/api/categorias/${categoriaId}`);
        expect([204, 404]).toContain(limpeza.status());
      }
      await api.close();
    }
  });

  test('USER: cria categoria própria e ADMIN não deve enxergá-la', async () => {
    const user = await loginUser();
    const admin = await loginAdmin();
    let categoriaId: number | undefined;

    try {
      const criada = await criarCategoria(user, `USER_${Date.now()}`);
      categoriaId = criada.id;

      const consultaUser = await user.get(`/api/categorias/${categoriaId}`);
      expect(consultaUser.status()).toBe(200);

      const consultaAdmin = await admin.get(`/api/categorias/${categoriaId}`);
      expect([403, 404]).toContain(consultaAdmin.status());

      const listaAdmin = await admin.get('/api/categorias');
      expect(listaAdmin.status()).toBe(200);
      const categoriasAdmin = await listaAdmin.json() as CategoriaResposta[];
      expect(categoriasAdmin.some(categoria => categoria.id === categoriaId)).toBe(false);
    } finally {
      if (categoriaId !== undefined) {
        const limpeza = await user.delete(`/api/categorias/${categoriaId}`);
        expect([204, 404]).toContain(limpeza.status());
      }
      await Promise.all([user.close(), admin.close()]);
    }
  });

  test('validações: rejeita payload vazio e consulta de ID inexistente', async () => {
    const api = await loginAdmin();
    try {
      const invalida = await api.post('/api/categorias', {});
      expect([400, 422]).toContain(invalida.status());

      const inexistente = await api.get('/api/categorias/2147483000');
      expect(inexistente.status()).toBe(404);
    } finally {
      await api.close();
    }
  });
});
