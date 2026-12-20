import { test, expect, Page } from '@playwright/test';
import { loginAdmin } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

const suffix = () => `${Date.now()}_${Math.floor(Math.random() * 10000)}`;

async function login(page: Page) {
  await page.goto(env.frontendUrl);
  await page.getByLabel('E-mail').fill(env.adminEmail);
  await page.getByLabel('Senha').fill(env.adminPassword);
  await page.getByRole('button', { name: 'Entrar' }).click();
  await expect(page.getByRole('heading', { name: 'Visão geral financeira' })).toBeVisible({ timeout: 15000 });
}

async function createAccount(api: Awaited<ReturnType<typeof loginAdmin>>, name: string, balance = 1000) {
  const response = await api.post('/api/contas', {
    nome: name, nomeBanco: 'Banco QA', tipoConta: 'CONTA_CORRENTE', moeda: 'BRL', saldo: balance, ativa: true,
  });
  expect([200, 201]).toContain(response.status());
  return await response.json() as { id: number };
}


async function createCategory(api: Awaited<ReturnType<typeof loginAdmin>>, name: string) {
  const response = await api.post('/api/categorias', {
    nome: name, descricao: 'Categoria criada pela suíte de UI', tipoCategoria: 'DESPESA', ativa: true,
  });
  expect([200, 201]).toContain(response.status());
  return await response.json() as { id: number };
}

test.describe('Fluxos funcionais pela interface', () => {
  test.skip(!env.allowMutations, 'Defina QA_ALLOW_MUTATIONS=true no .env para executar testes de escrita.');

  test('ADMIN cria e edita uma conta pela interface', async ({ page }) => {
    const api = await loginAdmin();
    const name = `QA_UI_CONTA_${suffix()}`;
    let accountId: number | undefined;
    try {
      await login(page);
      await page.getByRole('button', { name: 'Contas', exact: true }).click();
      await page.getByRole('button', { name: 'Novo registro' }).click();
      await expect(page.getByRole('heading', { name: 'Nova conta' })).toBeVisible();
      await page.getByLabel('Nome da conta').fill(name);
      await page.getByLabel('Banco').fill('Banco QA UI');
      await page.getByLabel('Saldo inicial').fill('1000');
      await page.getByRole('button', { name: 'Salvar' }).click();
      await expect(page.getByText('Operação realizada com sucesso.')).toBeVisible();
      const created = await api.get('/api/contas');
      const accounts = await created.json() as Array<{id:number;nome:string}>;
      accountId = accounts.find(x => x.nome === name)?.id;
      expect(accountId).toBeTruthy();

      // O fluxo de salvar já executa done() -> load() e atualiza a listagem.
      // Não recarregamos a página: o estado de navegação é controlado pelo React.
      await expect(page.getByRole('heading', { name: 'Contas' }).first()).toBeVisible();
      const row = page.locator('tr').filter({ hasText: name });
      await expect(row).toBeVisible();
      await row.locator('button[title^="Editar"]').click();
      await expect(page.getByRole('heading', { name: 'Editar conta' })).toBeVisible();
      await page.getByLabel('Nome da conta').fill(`${name}_EDITADA`);
      await page.getByRole('button', { name: 'Salvar' }).click();
      await expect(page.getByText(`${name}_EDITADA`)).toBeVisible();
    } finally {
      if (accountId) await api.delete(`/api/contas/${accountId}`);
      await api.close();
    }
  });

  test('ADMIN cadastra e exclui uma categoria pela interface', async ({ page }) => {
    const api = await loginAdmin();
    const name = `QA_UI_CATEGORIA_${suffix()}`;
    let categoryId: number | undefined;
    try {
      await login(page);
      await page.getByRole('button', { name: 'Categorias', exact: true }).click();
      await page.getByRole('button', { name: 'Novo registro' }).click();
      await page.getByRole('heading', { name: 'Nova categoria' }).waitFor();
      await page.getByLabel('Nome', { exact: true }).fill(name);
      await page.getByLabel('Descrição').fill('Categoria temporária de teste UI');
      await page.getByRole('button', { name: 'Salvar' }).click();
      await expect(page.getByText('Operação realizada com sucesso.')).toBeVisible();
      const response = await api.get('/api/categorias');
      const categories = await response.json() as Array<{id:number;nome:string}>;
      categoryId = categories.find(x => x.nome === name)?.id;
      expect(categoryId).toBeTruthy();

      // done() já recarrega os dados da listagem após o cadastro.
      await expect(page.getByRole('heading', { name: 'Categorias' }).first()).toBeVisible();
      const row = page.locator('tr').filter({ hasText: name });
      await expect(row).toBeVisible();
      page.once('dialog', dialog => dialog.accept());
      await row.locator('button[title^="Excluir"]').click();
      await expect(page.getByText(name)).toHaveCount(0);
      categoryId = undefined;
    } finally {
      if (categoryId) await api.delete(`/api/categorias/${categoryId}`);
      await api.close();
    }
  });

  test('ADMIN lança e exclui uma despesa pela interface', async ({ page }) => {
    const api = await loginAdmin();
    const id = suffix();
    const accountName = `QA_UI_TRANS_CONTA_${id}`;
    const categoryName = `QA_UI_TRANS_CAT_${id}`;
    let accountId: number | undefined;
    let categoryId: number | undefined;
    let transactionId: number | undefined;
    const description = `QA_UI_DESPESA_${id}`;
    try {
      const account = await createAccount(api, accountName, 1000); accountId = account.id;
      const category = await createCategory(api, categoryName); categoryId = category.id;
      await login(page);
      await page.getByRole('button', { name: 'Transações', exact: true }).click();
      await page.getByRole('button', { name: 'Novo registro' }).click();
      await page.getByLabel('Descrição').fill(description);
      await page.getByLabel('Valor').fill('25.75');
      await page.getByLabel('Data').fill(new Date().toISOString().slice(0, 10));
      await page.getByLabel('Tipo').selectOption('DESPESA');
      await page.getByLabel('Conta').selectOption(String(accountId));
      await page.getByLabel('Categoria').selectOption(String(categoryId));
      await page.getByRole('button', { name: 'Salvar' }).click();
      await expect(page.getByText('Operação realizada com sucesso.')).toBeVisible();
      const response = await api.get('/api/transacoes');
      const transactions = await response.json() as Array<{id:number;descricao:string}>;
      transactionId = transactions.find(x => x.descricao === description)?.id;
      expect(transactionId).toBeTruthy();

      // done() já recarrega os dados da listagem após o lançamento.
      await expect(page.getByRole('heading', { name: 'Transações' }).first()).toBeVisible();
      const row = page.locator('tr').filter({ hasText: description });
      await expect(row).toBeVisible();
      page.once('dialog', dialog => dialog.accept());
      await row.locator('button[title^="Excluir"]').click();
      await expect(page.getByText(description)).toHaveCount(0);
      transactionId = undefined;
    } finally {
      if (transactionId) await api.delete(`/api/transacoes/${transactionId}`);
      if (categoryId) await api.delete(`/api/categorias/${categoryId}`);
      if (accountId) await api.delete(`/api/contas/${accountId}`);
      await api.close();
    }
  });

  test('ADMIN realiza transferência entre duas contas pela interface', async ({ page }) => {
    const api = await loginAdmin();
    const id = suffix();
    let originId: number | undefined;
    let destinationId: number | undefined;
    const description = `QA_UI_TRANSFERENCIA_${id}`;
    try {
      originId = (await createAccount(api, `QA_UI_ORIGEM_${id}`, 1500)).id;
      destinationId = (await createAccount(api, `QA_UI_DESTINO_${id}`, 250)).id;
      await login(page);
      await page.getByRole('button', { name: 'Transferências', exact: true }).click();
      await page.getByRole('button', { name: 'Novo registro' }).click();
      await expect(page.getByRole('heading', { name: 'Nova transferência' })).toBeVisible();
      await page.getByLabel('Descrição').fill(description);
      await page.getByLabel('Valor').fill('100');
      await page.getByLabel('Data').fill(new Date().toISOString().slice(0, 10));
      await page.getByLabel('Conta de origem').selectOption(String(originId));
      await page.getByLabel('Conta de destino').selectOption(String(destinationId));
      await page.getByRole('button', { name: 'Salvar' }).click();
      await expect(page.getByText('Operação realizada com sucesso.')).toBeVisible();
      const transferList = await api.get('/api/transferencias');
      const transferencias = await transferList.json() as Array<{descricao:string}>;
      expect(transferencias.some(x => x.descricao === description)).toBeTruthy();
      const origin = await api.get(`/api/contas/${originId}`);
      const destination = await api.get(`/api/contas/${destinationId}`);
      expect((await origin.json()).saldo).toBe(1400);
      expect((await destination.json()).saldo).toBe(350);
    } finally {
      if (originId) await api.delete(`/api/contas/${originId}`);
      if (destinationId) await api.delete(`/api/contas/${destinationId}`);
      await api.close();
    }
  });
});
