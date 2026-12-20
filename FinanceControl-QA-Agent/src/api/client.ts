
import {
  APIRequestContext,
  expect,
  request
} from '@playwright/test';

import { env } from '../config/env.js';

export interface LoginResponse {
  tipo: string;
  token: string;
  expiracaoMs: number;
  usuario: {
    id: number;
    nome: string;
    email: string;
    papel: 'ADMIN' | 'USER';
  };
}

export class FinanceControlApi {
  private constructor(
    private readonly context: APIRequestContext,
    public readonly auth: LoginResponse
  ) {}

  // =====================================================
  // AUTENTICAÇÃO
  // =====================================================

  static async login(
    email: string,
    senha: string
  ): Promise<FinanceControlApi> {

    if (!email || !senha) {
      throw new Error(
        'Credenciais QA não configuradas. Confira o arquivo .env.'
      );
    }

    const context = await request.newContext({
      baseURL: env.baseUrl,
      extraHTTPHeaders: {
        Accept: 'application/json',
        'Content-Type': 'application/json'
      }
    });

    try {
      const response = await context.post('/api/auth/login', {
        data: {
          email,
          senha
        }
      });

      console.log('\n========== DIAGNÓSTICO LOGIN ==========');
      console.log({
        url: `${env.baseUrl}/api/auth/login`,
        method: 'POST',
        email,
        status: response.status(),
        statusText: response.statusText(),
        headers: response.headers()
      });

      if (!response.ok()) {
        const body = await response.text();

        console.error('Resposta de erro do login:', {
          status: response.status(),
          body: body || '(corpo vazio)'
        });

        console.log('=======================================\n');

        throw new Error(
          `Falha na autenticação. HTTP ${response.status()}. ` +
          `Verifique os logs de diagnóstico.`
        );
      }

      const auth = await response.json() as LoginResponse;

      expect(
        auth.token,
        'Resposta de login deve conter JWT'
      ).toBeTruthy();

      expect(
        auth.usuario,
        'Resposta de login deve conter usuário'
      ).toBeTruthy();

      console.log('Login realizado:', {
        usuario: auth.usuario.email,
        papel: auth.usuario.papel,
        tokenRecebido: Boolean(auth.token)
      });

      console.log('=======================================\n');

      return new FinanceControlApi(context, auth);

    } catch (error) {
      await context.dispose();
      throw error;
    }
  }

  // =====================================================
  // GET
  // =====================================================

  async get(path: string) {
    const response = await this.context.get(path, {
      headers: {
        Authorization: `Bearer ${this.auth.token}`,
        Accept: 'application/json'
      }
    });

    this.logResponse('GET', path, response.status());

    if (!response.ok()) {
      console.error('Erro GET:', await response.text());
    }

    return response;
  }

  // =====================================================
  // POST
  // =====================================================

  async post(path: string, data?: unknown) {
    const response = await this.context.post(path, {
      data,
      headers: {
        Authorization: `Bearer ${this.auth.token}`,
        Accept: 'application/json',
        'Content-Type': 'application/json'
      }
    });

    this.logResponse('POST', path, response.status());

    if (!response.ok()) {
      console.error('Erro POST:', await response.text());
    }

    return response;
  }

  // =====================================================
  // PUT
  // =====================================================

  async put(path: string, data?: unknown) {
    const response = await this.context.put(path, {
      data,
      headers: {
        Authorization: `Bearer ${this.auth.token}`,
        Accept: 'application/json',
        'Content-Type': 'application/json'
      }
    });

    this.logResponse('PUT', path, response.status());

    if (!response.ok()) {
      console.error('Erro PUT:', await response.text());
    }

    return response;
  }

  // =====================================================
  // DELETE
  // =====================================================

  async delete(path: string) {
    const response = await this.context.delete(path, {
      headers: {
        Authorization: `Bearer ${this.auth.token}`,
        Accept: 'application/json'
      }
    });

    this.logResponse('DELETE', path, response.status());

    if (!response.ok()) {
      console.error('Erro DELETE:', await response.text());
    }

    return response;
  }

  // =====================================================
  // LOG
  // =====================================================

  private logResponse(
    method: string,
    path: string,
    status: number
  ) {
    console.log(`[QA API] ${method} ${path} -> HTTP ${status}`);
  }

  // =====================================================
  // ENCERRAMENTO
  // =====================================================

  async close() {
    await this.context.dispose();
  }
}

// =======================================================
// MÉTODOS DE ACESSO AOS USUÁRIOS DE TESTE
// =======================================================

export async function loginAdmin() {
  return FinanceControlApi.login(
    env.adminEmail,
    env.adminPassword
  );
}

export async function loginUser() {
  return FinanceControlApi.login(
    env.userEmail,
    env.userPassword
  );
}
