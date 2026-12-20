
import { test, expect, Page } from '@playwright/test';
import { env } from '../../src/config/env.js';

async function realizarLogin(
  page: Page,
  email: string,
  senha: string
) {
  await page.goto(env.frontendUrl);

  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Senha').fill(senha);

  await page.getByRole('button', { name: 'Entrar' }).click();

  await expect(
    page.getByRole('heading', { name: 'Visão geral financeira' })
  ).toBeVisible({ timeout: 15000 });

  await expect(page.getByText(email)).toBeVisible();

  await expect.poll(async () =>
    page.evaluate(() => localStorage.getItem('fc_token'))
  ).not.toBeNull();
}

test.describe('Autenticação FinanceControl', () => {

  test('Frontend local está disponível', async ({ page }) => {
    const response = await page.goto(env.frontendUrl);

    expect(response?.ok()).toBeTruthy();

    await expect(page.locator('body')).not.toBeEmpty();
  });

  test('Login apresenta campos de autenticação', async ({ page }) => {
    await page.goto(env.frontendUrl);

    await expect(page.getByLabel('E-mail')).toBeVisible();
    await expect(page.getByLabel('Senha')).toBeVisible();

    await expect(
      page.getByRole('button', { name: 'Entrar' })
    ).toBeVisible();
  });

  test('ADMIN consegue autenticar e acessar o Dashboard', async ({ page }) => {
    await realizarLogin(
      page,
      env.adminEmail,
      env.adminPassword
    );

    const usuario = await page.evaluate(() => {
      return JSON.parse(localStorage.getItem('fc_user') || 'null');
    });

    expect(usuario).not.toBeNull();
    expect(usuario.email).toBe(env.adminEmail);
    expect(usuario.papel).toBe('ADMIN');
  });

  test('USER consegue autenticar e acessar o Dashboard', async ({ page }) => {
    await realizarLogin(
      page,
      env.userEmail,
      env.userPassword
    );

    const usuario = await page.evaluate(() => {
      return JSON.parse(localStorage.getItem('fc_user') || 'null');
    });

    expect(usuario).not.toBeNull();
    expect(usuario.email).toBe(env.userEmail);
    expect(usuario.papel).toBe('USER');
  });

  test('Sessão persiste após atualização e logout encerra acesso', async ({ page }) => {
    await realizarLogin(
      page,
      env.adminEmail,
      env.adminPassword
    );

    // Atualiza a página e verifica persistência da sessão.
    await page.reload();

    await expect(
      page.getByRole('heading', { name: 'Visão geral financeira' })
    ).toBeVisible({ timeout: 15000 });

    await expect(page.getByText(env.adminEmail)).toBeVisible();

    await expect.poll(async () =>
      page.evaluate(() => localStorage.getItem('fc_token'))
    ).not.toBeNull();

    // Executa logout.
    await page.getByTitle('Sair').click();

    await expect(page.getByLabel('E-mail')).toBeVisible();
    await expect(page.getByLabel('Senha')).toBeVisible();

    // Verifica remoção dos dados da sessão.
    const sessao = await page.evaluate(() => ({
      token: localStorage.getItem('fc_token'),
      usuario: localStorage.getItem('fc_user')
    }));

    expect(sessao.token).toBeNull();
    expect(sessao.usuario).toBeNull();

    // Atualiza a página após logout.
    await page.reload();

    await expect(page.getByLabel('E-mail')).toBeVisible();
    await expect(page.getByLabel('Senha')).toBeVisible();
  });

});
