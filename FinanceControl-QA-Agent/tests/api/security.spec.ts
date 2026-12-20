import { test, expect, request } from '@playwright/test';
import { env } from '../../src/config/env.js';
import { loginAdmin, loginUser } from '../../src/api/client.js';

const protectedEndpoints = ['/api/contas', '/api/dashboard'];

test.describe('Segurança - autenticação e autorização JWT', () => {
  test('bloqueia endpoints protegidos sem token', async () => {
    const http = await request.newContext({ baseURL: env.baseUrl, extraHTTPHeaders: { Accept: 'application/json' } });
    try {
      for (const path of protectedEndpoints) {
        const response = await http.get(path);
        expect([401, 403], `${path} sem token`).toContain(response.status());
      }
    } finally { await http.dispose(); }
  });

  test('bloqueia token inválido, malformado e esquema diferente de Bearer', async () => {
    const http = await request.newContext({ baseURL: env.baseUrl, extraHTTPHeaders: { Accept: 'application/json' } });
    try {
      const invalid = await http.get('/api/contas', { headers: { Authorization: 'Bearer token-invalido' } });
      expect([401, 403]).toContain(invalid.status());
      const malformed = await http.get('/api/dashboard', { headers: { Authorization: 'Bearer abc.def.ghi' } });
      expect([401, 403]).toContain(malformed.status());
      const wrongScheme = await http.get('/api/contas', { headers: { Authorization: 'Basic dGVzdGU6dGVzdGU=' } });
      expect([401, 403]).toContain(wrongScheme.status());
    } finally { await http.dispose(); }
  });

  test('rejeita login com payload ausente ou campos inválidos', async () => {
    const http = await request.newContext({ baseURL: env.baseUrl, extraHTTPHeaders: { Accept: 'application/json', 'Content-Type': 'application/json' } });
    try {
      const empty = await http.post('/api/auth/login', { data: {} });
      expect([400, 422]).toContain(empty.status());
      const invalidEmail = await http.post('/api/auth/login', { data: { email: 'email-invalido', senha: 'senha-qualquer' } });
      expect([400, 422]).toContain(invalidEmail.status());
      const blankPassword = await http.post('/api/auth/login', { data: { email: env.adminEmail, senha: '' } });
      expect([400, 422]).toContain(blankPassword.status());
    } finally { await http.dispose(); }
  });

  test('rejeita credenciais incorretas sem emitir token', async () => {
    const http = await request.newContext({ baseURL: env.baseUrl, extraHTTPHeaders: { Accept: 'application/json', 'Content-Type': 'application/json' } });
    try {
      const response = await http.post('/api/auth/login', { data: { email: env.adminEmail, senha: `${env.adminPassword}-senha-incorreta` } });
      expect([401, 403]).toContain(response.status());
      const body = await response.text();
      expect(body).not.toContain('"token"');
    } finally { await http.dispose(); }
  });

  test('tokens válidos autenticam ADMIN e USER sem compartilhar identidade', async () => {
    const [admin, user] = await Promise.all([loginAdmin(), loginUser()]);
    try {
      expect(admin.auth.token).toBeTruthy();
      expect(user.auth.token).toBeTruthy();
      expect(admin.auth.usuario.papel).toBe('ADMIN');
      expect(user.auth.usuario.papel).toBe('USER');
      expect(admin.auth.usuario.id).not.toBe(user.auth.usuario.id);
      const [adminResponse, userResponse] = await Promise.all([admin.get('/api/dashboard'), user.get('/api/dashboard')]);
      expect(adminResponse.status()).toBe(200);
      expect(userResponse.status()).toBe(200);
    } finally { await Promise.all([admin.close(), user.close()]); }
  });

  test('token de USER não permite consultar recurso de outro usuário', async () => {
    const admin = await loginAdmin();
    const user = await loginUser();
    let accountId: number | undefined;
    try {
      const created = await admin.post('/api/contas', {
        nome: `QA_SECURITY_${Date.now()}`, nomeBanco: 'Banco QA Security',
        tipoConta: 'CONTA_CORRENTE', moeda: 'BRL', saldo: 10, ativa: true
      });
      expect(created.status()).toBe(201);
      accountId = (await created.json()).id;
      const response = await user.get(`/api/contas/${accountId}`);
      expect([403, 404]).toContain(response.status());
    } finally {
      if (accountId !== undefined) await admin.delete(`/api/contas/${accountId}`);
      await Promise.all([admin.close(), user.close()]);
    }
  });
});
