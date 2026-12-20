# FinanceControl Web

Frontend do FinanceControl em React, TypeScript e Vite.

## Requisitos
- Node.js 20.19+ ou 22.12+
- Backend FinanceControl em execução (padrão: `http://localhost:8080`)

## Configuração
1. Instale as dependências: `npm ci`
2. Copie `.env.example` para `.env` se precisar alterar a URL da API.
3. Execute `npm run dev`.

A variável `VITE_API_URL` deve conter a URL base incluindo `/api`, por exemplo `http://localhost:8080/api`.

## Validação
- `npm run build`: verificação TypeScript e build de produção.
- `npm run lint`: análise ESLint.

## Módulos
Dashboard, contas, transações, categorias, cartões (compras, faturas e pagamentos), investimentos (aplicações e resgates), transferências e relatórios.

A autenticação usa `/auth/login`, guarda o JWT no armazenamento local do navegador e adiciona `Authorization: Bearer` automaticamente nas chamadas protegidas. Em resposta 401, a sessão local é encerrada.

## Observações sobre o contrato atual da API
A interface implementa somente operações expostas pela especificação OpenAPI fornecida. A API atual não expõe atualização/exclusão de investimentos, atualização/exclusão de cartões, nem edição/exclusão de transferências. Essas ações não são simuladas no Frontend.
