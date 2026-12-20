# FinanceControl QA Agent

Agente híbrido de QA, executado localmente no Windows:
- Playwright + TypeScript para testes determinísticos de API e navegador.
- Validações explícitas para autenticação, relatórios e isolamento entre usuários.
- Análise opcional por IA dos resultados JSON do Playwright.
- Testes de escrita são habilitados explicitamente por `QA_ALLOW_MUTATIONS=true`.

## Pré-requisitos
- Node.js 20 ou superior (recomendado Node 22 LTS)
- FinanceControl Backend em `http://localhost:8080`
- FinanceControl Frontend em `http://localhost:5173`

## Instalação
```powershell
npm install
npx playwright install chromium
Copy-Item .env.example .env
```
Edite `.env` com os usuários ADMIN e USER existentes na base. O usuário autorizou o uso de dados descartáveis nesta base; os testes CRUD criam e removem apenas os registros identificados com `QA_TEST_`.

## Execução dos testes CRUD\n\nPara habilitar os testes de escrita, configure `QA_ALLOW_MUTATIONS=true` no `.env`. Os testes atuais criam contas temporárias e tentam removê-las também quando ocorre falha.\n\n```powershell\nnpm run typecheck\nnpm run test:accounts\n```\n\n## Primeira execução
```powershell
npm run typecheck
npm run test:api
npm run test:ui
npm run report
```
Os testes de login exigem os dois usuários QA. Os testes de leitura não alteram dados.

## Política de segurança
- Use uma base SQL Server separada para QA, com dados descartáveis.
- Não habilite `QA_ALLOW_MUTATIONS` até confirmar que Backend e banco apontam para a base de QA.
- Testes de criação/alteração/exclusão devem ser adicionados com preparação e limpeza explícitas.
- Não coloque tokens, senhas ou `.env` no Git.
- A análise por IA recebe somente o resumo de falhas; revise o conteúdo antes de compartilhar qualquer evidência.

## Análise com IA (opcional)
Configure `OPENAI_API_KEY` no `.env` e rode:
```powershell
npm run ai:analyze
```
Sem chave, o script apenas imprime um resumo local do relatório. O modelo pode ser alterado por `OPENAI_MODEL`.

## Escopo inicial implementado
- Health check e autenticação ADMIN/USER.
- Verificação de rotas protegidas sem JWT.
- Estrutura dos cinco relatórios para os dois perfis.
- Verificação de não compartilhamento de IDs de contas entre usuários.\n- CRUD de contas ADMIN e USER, validações e isolamento.
- Smoke tests do Frontend e presença dos campos de login.

## Próximas expansões
Adicionar cenários CRUD para categorias, transações, transferências, investimentos e cartões; regras financeiras e fluxos completos de navegador.


### Regras consideradas nos testes de Contas

- O cadastro/edição de conta não altera o saldo; saldos são modificados por movimentações financeiras.
- A exclusão de conta é lógica: o registro permanece para preservar o histórico, com `ativa=false`.

## Testes por módulo

- `npm run test:accounts`: CRUD, validações e isolamento de contas.
- `npm run test:categories`: CRUD, validações e isolamento de categorias.
- `npm run test:core`: executa os testes de contas e categorias.

Os testes que criam ou removem dados exigem `QA_ALLOW_MUTATIONS=true`. Eles criam registros identificados com `QA_TEST_` e tentam remover os próprios registros ao final. Não limpam tabelas nem alteram registros preexistentes.

### Regras de categoria verificadas

- Categoria possui nome, tipo (`RECEITA` ou `DESPESA`), status e descrição opcional.
- A categoria pertence ao usuário autenticado; outro usuário não deve consultá-la.
- A exclusão é física: após excluir, a consulta pelo ID deve retornar HTTP 404.

### Testes de transações

- `npm run test:transactions`: executa os testes de transações.
- `npm run test:core`: executa contas, categorias e transações.

As transações são testadas conforme as regras encontradas no backend:
- Receita aumenta o saldo da conta.
- Despesa reduz o saldo e não pode deixar a conta negativa.
- Edição reverte o efeito anterior e aplica o novo movimento.
- Exclusão reverte o efeito financeiro e remove a transação.
- A categoria deve estar ativa e corresponder ao tipo da transação.
- A conta deve estar ativa e pertencer ao usuário autenticado.
- Um usuário não pode consultar transações de outro usuário.

Os testes criam contas e categorias temporárias com prefixo `QA_TEST_TRANSACAO_`, removem as transações antes das categorias e tentam limpar os registros criados. Não executam limpeza global nem alteram registros preexistentes.

### Testes de transferências

- `npm run test:transfers`: executa os testes de transferências.
- `npm run test:core`: executa contas, categorias, transações e transferências.

Regras verificadas conforme `TransferenciaService` e `TransferenciaController`:
- A transferência exige contas de origem e destino pertencentes ao usuário autenticado.
- As contas devem ser diferentes, ativas e utilizar a mesma moeda.
- O valor deve ser maior que zero e não pode exceder o saldo da origem.
- A operação debita a origem e credita o destino.
- A listagem retorna somente transferências das contas do usuário autenticado.
- A API atual não disponibiliza consulta individual, edição ou exclusão de transferências; esses cenários não são simulados.

**Atenção aos dados de teste:** o backend não oferece exclusão de transferências. Os testes que criam transferências deixam os registros no histórico e inativam as contas temporárias ao final. As transferências são identificadas por descrições com prefixo `QA_TEST_TRANSFERENCIA_` ou `QA_TEST_USER_TRANSFERENCIA_`. Nenhuma tabela é limpa e nenhum registro preexistente é alterado.


### Testes de investimentos

- `npm run test:investments`: executa os testes de aplicações e resgates.
- `npm run test:core`: executa contas, categorias, transações, transferências e investimentos.

Regras verificadas conforme `InvestimentoService`, `InvestimentoController` e DTOs do backend:
- A aplicação debita o valor da conta de origem e registra o investimento.
- A conta de origem deve pertencer ao usuário, estar ativa e possuir a mesma moeda do investimento.
- O valor aplicado deve ser positivo e não pode exceder o saldo da conta.
- A data de aplicação não pode ser futura e o vencimento, quando informado, deve ser posterior à aplicação.
- Resgates parciais e totais creditam a conta de destino e são registrados no histórico.
- O total resgatado não pode ultrapassar o valor aplicado.
- A conta de destino deve pertencer ao usuário, estar ativa e possuir a mesma moeda do investimento.
- O histórico de investimentos e resgates respeita o usuário autenticado.

**Atenção aos dados de teste:** a API atual não disponibiliza exclusão de investimentos ou resgates. Os testes que criam aplicações e resgates preservam esses registros históricos e inativam as contas temporárias ao final. As aplicações são identificadas pelo prefixo `QA_TEST_CDB_` e as contas pelo prefixo `QA_TEST_INVEST_`. Não há limpeza global nem alteração de registros preexistentes.

## Testes de cartões de crédito

Execute os testes do módulo de cartões:

```bash
npm run test:cards
```

A suíte cobre cadastro e consulta de cartões, compras à vista e parceladas, comprometimento do limite, faturas, fechamento, pagamento integral, rejeição de pagamento duplicado ou insuficiente e isolamento entre usuários.

As compras não devem debitar a conta de pagamento no momento da compra. O débito na conta ocorre no pagamento da fatura. A API atual não disponibiliza endpoints para excluir cartões ou compras; os registros de teste permanecem no histórico e as contas temporárias são inativadas ao final. As categorias referenciadas por compras também permanecem para preservar integridade histórica.

Para executar os módulos já implementados, incluindo cartões:

```bash
npm run test:core
```


## Evolução 06 — Dashboard e Relatórios

Novos comandos:

```powershell
npm run test:dashboard
npm run test:reports
npm run test:core
```

Os testes de escrita exigem `QA_ALLOW_MUTATIONS=true`. Registros de transação e categorias são removidos ao final; contas de teste são inativadas. O arquivo `.env` local não é distribuído no ZIP; mantenha seu `.env` atual ao atualizar o projeto.


## Evolução 07 — Fluxo integrado ponta a ponta

Novo comando:

```powershell
npm run test:integration
```

O cenário percorre receita, despesa, transferência, aplicação, resgate, compra no cartão, fechamento e pagamento de fatura. Ao final, compara os saldos das contas, investimentos líquidos, Dashboard e posição patrimonial. O fluxo exige `QA_ALLOW_MUTATIONS=true`.

**Atenção aos dados de teste:** a API não disponibiliza exclusão de transferências, investimentos, resgates, cartões, compras e pagamentos de fatura. Esses históricos permanecem no banco. As transações comuns criadas pelo cenário são removidas e as contas de teste são inativadas. A categoria usada pela compra também permanece, pois está referenciada pelo histórico do cartão.


## Correção da Evolução 07 — conciliação de saldos

Ajustadas as expectativas do teste integrado para incluir os saldos iniciais de R$ 5.500 das duas contas temporárias. A variação esperada de saldo total das contas é R$ 5.350; investimento líquido R$ 700; variação patrimonial R$ 6.050. Nenhuma regra de negócio do backend foi alterada.


## Correção 02 da Evolução 07 — escopo de movimentações por conta

O `RelatorioService.obterMovimentacoesPorConta` agrupa exclusivamente registros de `Transacao` no período. Transferências e resgates atualizam saldos e possuem históricos próprios, mas não geram registros `Transacao`; portanto, a conta de reserva não deve aparecer nesse relatório apenas por receber transferência/resgate. O teste integrado agora valida esse contrato sem alterar o backend.


## Evolução 08 — Segurança de autenticação e autorização

Novo comando:

```powershell
npm run test:security
```

A suíte verifica acesso sem token, token inválido/malformado, esquema de autenticação incorreto, validação do payload de login, credenciais inválidas, autenticação de ADMIN/USER e isolamento de recurso entre usuários. O teste de isolamento cria uma conta temporária e a inativa ao final. Mantenha seu `.env` local; ele não é distribuído no ZIP.

A suíte não fabrica token expirado nem testa concorrência: isso exigiria controle determinístico de expiração/relógio ou cenários específicos de disputa de saldo.


## Evolução 09 — Integridade financeira

Novo comando:

```powershell
npm run test:integrity
```

A suíte valida:
- Precisão de centavos em receitas e despesas (`0,10`, `0,03`) e reversão do saldo após exclusão.
- Rejeição de valores zero, negativos e inferiores a R$ 0,01 sem alteração do saldo.
- Rejeição de aplicação de investimento com data futura, sem débito na conta nem persistência do investimento.

Os testes usam contas e categorias temporárias. Transações criadas no teste de precisão são excluídas e seus efeitos financeiros revertidos; contas são inativadas. O teste de data futura não deve criar investimento. Mantenha `QA_ALLOW_MUTATIONS=true` e seu `.env` local. Nenhum teste altera registros preexistentes.

## Evolution 10 — testes de interface (Playwright)

A suíte `tests/ui` valida autenticação, persistência de sessão, logout, navegação entre os módulos, abertura de formulários, filtros de relatórios e navegação responsiva.

Pré-requisitos: frontend e backend em execução, variáveis `FRONTEND_URL`, `QA_ADMIN_EMAIL` e `QA_ADMIN_PASSWORD` configuradas no `.env` local.

Executar somente os testes de interface:

```bash
npm run test:ui
```

Os novos cenários de navegação são somente de leitura: abrem telas e formulários, mas não cadastram nem alteram registros financeiros.

## Evolution 11 — fluxos funcionais pela interface

A suíte `tests/ui/functional.spec.ts` acrescenta quatro cenários de escrita pela interface:
- Cadastro e edição de conta.
- Cadastro e exclusão de categoria.
- Lançamento e exclusão de despesa.
- Transferência entre duas contas, com conferência dos saldos após a operação.

Execute com backend e frontend ativos e `QA_ALLOW_MUTATIONS=true`:

```powershell
npm run test:ui
```

Os cenários criam registros temporários com prefixo `QA_UI_`. Contas temporárias são inativadas ao final; categorias e transações temporárias são excluídas. A transferência não possui endpoint de exclusão e seu histórico permanece no banco; as duas contas usadas no cenário são inativadas. Os testes consultam a API para localizar os IDs e realizar a limpeza. Nenhum registro preexistente é excluído.
