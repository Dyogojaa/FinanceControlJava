import { test, expect } from '@playwright/test';
import { loginAdmin, loginUser } from '../../src/api/client.js';
import { env } from '../../src/config/env.js';

test('ADMIN e USER recebem apenas contas próprias (IDs configurados)', async () => {
  test.skip(!env.adminEmail || !env.userEmail, 'Configure os usuários QA no .env.');
  const admin = await loginAdmin();
  const user = await loginUser();
  try {
    const [adminResponse, userResponse] = await Promise.all([admin.get('/api/contas'), user.get('/api/contas')]);
    expect(adminResponse.status()).toBe(200);
    expect(userResponse.status()).toBe(200);
    const adminAccounts = await adminResponse.json() as Array<{id:number}>;
    const userAccounts = await userResponse.json() as Array<{id:number}>;
    const adminIds = new Set(adminAccounts.map(x => x.id));
    const userIds = new Set(userAccounts.map(x => x.id));
    expect([...adminIds].some(id => userIds.has(id)), 'Não deve haver IDs de contas compartilhados entre usuários').toBe(false);
  } finally { await Promise.all([admin.close(), user.close()]); }
});
