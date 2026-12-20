import { test, expect, request } from '@playwright/test';
import { env } from '../../src/config/env.js';
import { loginAdmin, loginUser } from '../../src/api/client.js';

test('API responde no health check', async () => {
  const api = await request.newContext({ baseURL: env.baseUrl });
  const response = await api.get('/api/health');
  expect(response.status()).toBe(200);
  await api.dispose();
});

test('login ADMIN retorna token e papel ADMIN', async () => {
  const api = await loginAdmin();
  expect(api.auth.usuario.papel).toBe('ADMIN');
  await api.close();
});

test('login USER retorna token e papel USER', async () => {
  const api = await loginUser();
  expect(api.auth.usuario.papel).toBe('USER');
  await api.close();
});

test('rotas protegidas rejeitam chamada sem JWT', async () => {
  const api = await request.newContext({ baseURL: env.baseUrl });
  for (const path of ['/api/dashboard', '/api/contas', '/api/transacoes', '/api/relatorios/posicao-patrimonial']) {
    const response = await api.get(path);
    expect([401, 403], `${path} deve exigir autenticação`).toContain(response.status());
  }
  await api.dispose();
});
