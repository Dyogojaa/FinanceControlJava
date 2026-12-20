import { test, expect, Page } from '@playwright/test';
import { env } from '../../src/config/env.js';

async function loginAdmin(page: Page) {
  await page.goto(env.frontendUrl);
  await page.getByLabel('E-mail').fill(env.adminEmail);
  await page.getByLabel('Senha').fill(env.adminPassword);
  await page.getByRole('button', { name: 'Entrar' }).click();
  await expect(page.getByRole('heading', { name: 'Visão geral financeira' })).toBeVisible({ timeout: 15000 });
}

test.describe('Navegação e estrutura das páginas', () => {
  test.beforeEach(async ({ page }) => {
    await loginAdmin(page);
  });

  test('acessa os oito módulos pelo menu principal', async ({ page }) => {
    const pages = [
      ['Contas', 'Gerencie suas contas e saldos por moeda.'],
      ['Transações', 'Acompanhe todas as entradas e saídas.'],
      ['Categorias', 'Organize receitas e despesas por categoria.'],
      ['Cartões', 'Gerencie limites, compras, parcelas e faturas.'],
      ['Investimentos', 'Acompanhe aplicações e resgates pelo principal investido.'],
      ['Transferências', ''],
      ['Relatórios', 'Consulte extratos, evolução e composição do patrimônio.'],
      ['Dashboard', 'Visão geral financeira'],
    ] as const;

    for (const [label, expected] of pages) {
      await page.getByRole('button', { name: label, exact: true }).click();
      await expect(page.locator('.topbar h1')).toHaveText(label);
      if (expected) await expect(page.getByText(expected, { exact: false }).first()).toBeVisible();
    }
  });

  test('abre e fecha o formulário de nova conta sem gravar dados', async ({ page }) => {
    await page.getByRole('button', { name: 'Contas', exact: true }).click();
    await page.getByRole('button', { name: 'Novo registro' }).click();

    await expect(page.getByRole('heading', { name: 'Nova conta' })).toBeVisible();
    await expect(page.getByLabel('Nome da conta')).toBeVisible();
    await expect(page.getByLabel('Saldo inicial')).toBeVisible();
    await page.getByRole('button', { name: 'Cancelar' }).click();
    await expect(page.getByRole('heading', { name: 'Nova conta' })).toHaveCount(0);
  });

  test('abre o formulário de nova categoria com campos esperados', async ({ page }) => {
    await page.getByRole('button', { name: 'Categorias', exact: true }).click();
    await page.getByRole('button', { name: 'Novo registro' }).click();

    await expect(page.getByRole('heading', { name: 'Nova categoria' })).toBeVisible();
    await expect(page.getByLabel('Nome', { exact: true })).toBeVisible();
    await expect(page.getByLabel('Descrição')).toBeVisible();
    await expect(page.getByLabel('Tipo')).toBeVisible();
  });

  test('abre os controles de relatório e permite trocar o tipo', async ({ page }) => {
    await page.getByRole('button', { name: 'Relatórios', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Relatórios financeiros' })).toBeVisible();

    const selector = page.getByLabel('Relatório');
    await expect(selector).toBeVisible();
    await selector.selectOption('extrato');
    await expect(page.getByLabel('Data inicial')).toBeVisible();
    await expect(page.getByLabel('Data final')).toBeVisible();
    await selector.selectOption('evolucao');
    await expect(page.getByLabel('Ano')).toBeVisible();
  });

  test('menu mobile abre e fecha após selecionar uma página', async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 844 });
    await page.getByRole('button').filter({ has: page.locator('svg.lucide-menu') }).click();
    await expect(page.locator('.sidebar')).toHaveClass(/show/);
    await page.getByRole('button', { name: 'Contas', exact: true }).click();
    await expect(page.locator('.sidebar')).not.toHaveClass(/show/);
    await expect(page.locator('.topbar h1')).toHaveText('Contas');
  });
});
