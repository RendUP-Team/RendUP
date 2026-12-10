# Testes automatizados do RendUP — Releases 2 e 3

Esta pasta reúne os testes automatizados do RendUP. Ela mantém os testes criados na Sprint 1 e também contém os novos testes da Release 2, feitos com Cypress e Cucumber.

Os testes apenas verificam o comportamento do sistema. Eles não alteram os arquivos da aplicação dentro de `src/`.

## Testes da Release 3 — Sprint 4


US-028: tratar falhas de dependências externas, em `falhas-dependencias.feature`.

US-029: notificar eventos relevantes da jornada, em `notificacoes.feature`.

US-030: visualizar resumo e evolução da carteira, em `carteira.feature`.

US-031: consultar investimentos e movimentações, em `investimentos-movimentacoes.feature`.

US-032: gerenciar bloqueio judicial e histórico, em `bloqueio-judicial.feature`.

US-033: reconciliar saldo, investimentos e movimentações, em `reconciliacao.feature`.

Os casos CT-073 até CT-084 são testes de interface com respostas mockadas, conforme a tabela de rastreabilidade. A suíte de API contém verificações complementares das mesmas US, sem criar novos IDs de casos no plano. A regressão da release fica em `regressao-release3.feature`.

## Testes mantidos da Sprint 1

Os testes da Sprint 1 continuam disponíveis para verificar cadastro, login, controle de acesso por perfil, consulta e atualização do perfil, troca de senha, inativação de usuários, mensagens de erro e estados vazios.

Também existem testes de API para situações como acesso sem token, cadastro, consulta do próprio perfil, falta de permissão, atualização de dados, e-mail duplicado e troca de senha.

O teste de inativação administrativa é executado quando o e-mail e a senha do administrador são informados no terminal.

Os principais arquivos da Sprint 1 são:

`cypress/e2e/sprint1-ui.cy.js`

`cypress/api/sprint1-api.cy.js`

`cypress/api/admin-inativacao.cy.js`

## Testes da Sprint 2

Os testes da Sprint 2 cobrem as seguintes histórias:

US-015: validar entradas e controlar uso abusivo, no arquivo `validacao-abuso.feature`.

US-011: explorar e filtrar produtos financeiros, no arquivo `catalogo-produtos.feature`.

US-012: detalhar e comparar produtos financeiros, no arquivo `detalhe-comparacao.feature`.

US-013: administrar e importar produtos financeiros, no arquivo `administrar-produtos.feature`.

US-014: sincronizar o catálogo com uma fonte externa mockada, no arquivo `sincronizar-catalogo.feature`.

Os arquivos de teste mantêm os identificadores CT-033 até CT-042 para facilitar a rastreabilidade com o plano de testes.

## Testes da Sprint 3

Os cenários da Sprint 3 foram adicionados em arquivos Cucumber separados, sem substituir os testes anteriores. Eles mantêm os IDs CT-043 até CT-072 e usam os IDs de US da organização atual do Jira:

US-020: origem e metodologia dos resultados, em `metodologia-resultados.feature`.

US-021: assistente de IA para refinar a simulação, em `assistente-ia.feature`.

US-018: confirmação de operações críticas, em `operacoes-criticas.feature`.

US-024: prévia e contratação de investimento, em `contratacao.feature`.

US-025: prévia e confirmação de resgate, em `resgate.feature`.

US-026: consolidação de regras financeiras e tributárias, em `regras-financeiras.feature`.

US-019: simulação e comparação de cenários, em `simulacao.feature`.

US-022: recuperação e compartilhamento de simulações, em `simulacoes.feature`.

US-017: idempotência das operações financeiras, em `operacoes-idempotentes.feature`.

US-023: depósito e consulta de saldo, em `saldo.feature`.

Os passos desses cenários ficam em `cypress/support/step_definitions/sprint3.steps.js`. As evidências da Sprint 3 são salvas em `release2-sprint3/`, mantendo a pasta de evidências da Sprint 2 separada.

Também foi criado `cypress/api/sprint3-api.cy.js` para as verificações reais de API de simulação, histórico, resumo compartilhável, idempotência, depósito e saldo.

## Arquivos importantes

`cypress.cucumber.config.cjs` configura a execução dos arquivos `.feature`.

`cypress/e2e/features/` contém os cenários escritos em Gherkin.

`cypress/support/step_definitions/sprint2.steps.js` mantém os passos da Sprint 2, os dados mockados e o registro das screenshots.

`cypress/support/step_definitions/sprint3.steps.js` contém os passos, mocks e registros de evidência da Sprint 3.

`cypress/support/step_definitions/sprint4.steps.js` contém os passos, mocks e registros de evidência da Sprint 4.

`cypress/api/sprint2-api.cy.js` e `cypress/api/sprint3-api.cy.js` contêm os testes que fazem chamadas reais ao backend.

`cypress/api/sprint4-api.cy.js` contém os testes reais de falha de dependência, notificações, carteira, investimentos, bloqueio judicial e reconciliação.

`cypress.api.config.cjs` configura os testes de API.

`cypress/evidence/` guarda os relatórios gerados e o registro da regressão.

## Como os testes funcionam

Os testes de interface usam `cy.intercept()` para simular as respostas da API. Isso permite testar a tela sem depender de todos os dados do backend.

Os testes de API usam o backend real e precisam que o Spring Boot e o PostgreSQL estejam funcionando.

Por isso, os testes de interface e os testes de API são complementares. Os testes de interface verificam a experiência do usuário, enquanto os testes de API verificam autenticação, autorização, validações, códigos HTTP e regras do backend.

## Requisitos

Antes de executar os testes, instale o Node.js e o npm e instale as dependências dentro desta pasta:

```bash
npm install
```

Para os testes de interface, o frontend deve estar disponível em `http://localhost:4200`.

Para os testes de API, o backend deve estar disponível em `http://localhost:8080` e o PostgreSQL deve estar iniciado.

## Executando no Linux

Em um terminal, inicie o backend:

```bash
cd backend
./mvnw spring-boot:run
```

Em outro terminal, inicie o frontend:

```bash
cd frontend
npm install
npm start
```

Em um terceiro terminal, entre nesta pasta e execute os testes:

```bash
cd cypress
npm install
```

Para executar todos os cenários Cucumber existentes:

```bash
npm run test:cucumber
```

Para executar os testes de API da Sprint 2:

```bash
npm run test:api:sprint2
```

Para executar os cenários Cucumber da Sprint 3:

```bash
npm run test:cucumber:sprint3
```

Para executar apenas o smoke da Sprint 3:

```bash
npm run test:smoke:sprint3
```

Para executar apenas a regressão da Sprint 3:

```bash
npm run test:regressao:sprint3
```

Para executar a API da Sprint 3:

```bash
npm run test:api:sprint3
```

Para executar todos os cenários Cucumber da Sprint 4:

```bash
npm run test:cucumber:sprint4
```

Para executar apenas o smoke da Sprint 4:

```bash
npm run test:smoke:sprint4
```

Para executar a regressão da Sprint 4:

```bash
npm run test:regressao:sprint4
```

Para executar a API da Sprint 4:

```bash
npm run test:api:sprint4
```

Para executar os testes da Sprint 1:

```bash
npm run test:e2e
npm run test:e2e:open
npm run test:api
npm run test:api:open
```

Para executar somente os cenários de smoke:

```bash
npm run test:smoke
```

Para executar a regressão da Release 2:

```bash
npm run test:regressao
```

O comando `npm run test:regressao` também inclui os cenários marcados com `@regressao` da Release 3, incluindo a Sprint 4.

Para abrir o Cypress e executar os testes de forma interativa:

```bash
npm run test:cucumber:open
```

Para executar apenas uma funcionalidade:

```bash
npx cypress run --config-file cypress.cucumber.config.cjs --spec "cypress/e2e/features/catalogo-produtos.feature"
```

## Executando no Windows PowerShell

```powershell
cd .\cypress
npm install
npm run test:cucumber
npm run test:api:sprint2
npm run test:cucumber:sprint3
npm run test:api:sprint3
npm run test:cucumber:sprint4
npm run test:api:sprint4
```

Para executar os testes da Sprint 1:

```powershell
npm run test:e2e
npm run test:e2e:open
npm run test:api
npm run test:api:open
```

Para executar os testes administrativos da API, informe as credenciais somente no terminal atual:

```powershell
$env:RENDUP_ADMIN_EMAIL = "admin@investimentos.com"
$env:RENDUP_ADMIN_PASSWORD = "HDzcVpSOYsG+aZAE"
npm run test:api:sprint2
```

Sem essas variáveis, os testes que precisam de administrador aparecem como pendentes.

Para executar somente o smoke e a regressão da Sprint 3:

```powershell
npm run test:smoke:sprint3
npm run test:regressao:sprint3
```

Para executar o smoke e a regressão da Sprint 4:

```powershell
npm run test:smoke:sprint4
npm run test:regressao:sprint4
```

Para executar o teste opcional de inativação administrativa da Sprint 1, use as mesmas variáveis e rode:

```powershell
npm run test:api
```

## Tags usadas nos testes Cucumber

`@R2` e `@S2` identificam os cenários da Release 2 e da Sprint 2.

`@R2` e `@S3` identificam os cenários da Release 2 e da Sprint 3.

`@R3` e `@S4` identificam os cenários da Release 3 e da Sprint 4.

`@US-011` até `@US-015` relacionam os cenários da Sprint 2 às histórias do plano.

`@US-017`, `@US-018`, `@US-019`, `@US-020`, `@US-021`, `@US-022`, `@US-023`, `@US-024`, `@US-025` e `@US-026` relacionam os cenários da Sprint 3 às histórias organizadas no Jira.

`@US-028`, `@US-029`, `@US-030`, `@US-031`, `@US-032` e `@US-033` relacionam os cenários da Sprint 4 às histórias organizadas no Jira.

`@smoke` identifica os cenários mais importantes para uma verificação rápida.

`@regressao` identifica os cenários que devem ser repetidos para confirmar que as alterações não quebraram os fluxos existentes.

`@excecao` identifica cenários de erro, validação, limite de uso ou acesso negado.

`@api` identifica cenários relacionados à proteção ou limitação da API.

Para executar uma tag específica:

```bash
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@smoke"
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@regressao"
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@S3 and @smoke"
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@S3 and @regressao"
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@R3 and @S4"
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@R3 and @S4 and @smoke"
npx cypress run --config-file cypress.cucumber.config.cjs --env tags="@R3 and @S4 and @regressao"
```

## Onde ficam as evidências

Depois da execução dos testes Cucumber, os vídeos ficam em:

`cypress/cypress/videos/`

As screenshots ficam em:

`cypress/cypress/screenshots/`

Os relatórios Cucumber ficam em:

`cypress/evidence/`

O registro da regressão anterior fica em:

`cypress/evidence/regressao-release2-sprint2.txt`

O relatório HTML e o JSON são recriados pela execução Cucumber em `cypress/evidence/`. As evidências específicas dos casos da Sprint 3 ficam em `cypress/screenshots/release2-sprint3/` e os vídeos da execução em `cypress/videos/`.

Se quiser manter as evidências de execuções anteriores, use `trashAssetsBeforeRuns=false` no comando do Cypress.

## Observações

Os testes de interface da Sprint 2 e da Sprint 3 usam mocks para isolar a interface. Os testes de API usam o backend real.

Os testes de API precisam do backend e do banco de dados iniciados.

