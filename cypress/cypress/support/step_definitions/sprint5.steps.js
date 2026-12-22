import { Before, Given, When, Then } from "@badeball/cypress-cucumber-preprocessor";

const API = "**/api/v1";
const NOTIFICATIONS_PAGE_URL = /\/api\/v1\/notificacoes(?:\?.*)?$/;
const NOTIFICATIONS_UNREAD_URL = /\/api\/v1\/notificacoes\/nao-lidas\/count(?:\?.*)?$/;

const investor = {
  id: "investor-sprint5-001",
  nome: "Ana Souza",
  email: "ana.souza@example.test",
  ativo: true,
  perfilUsuario: "INVESTIDOR",
  perfilInvestidor: "CONSERVADOR",
  permissoes: ["ROLE_INVESTIDOR"],
};

const admin = {
  id: "admin-sprint5-001",
  nome: "Administrador QA Sprint 5",
  email: "admin.sprint5@example.test",
  ativo: true,
  perfilUsuario: "ADMIN",
  perfilInvestidor: "CONSERVADOR",
  permissoes: ["ROLE_ADMIN", "JOB_FINANCEIRO_EXECUTAR", "INVESTIMENTO_VISUALIZAR_TODOS"],
};

const product = {
  id: "produto-sprint5-cdb",
  tipoProduto: "CDB",
  nome: "CDB Liquidez Diária",
  descricao: "Renda fixa para manter seu dinheiro acessível.",
  indexador: "CDI",
  percentualIndexador: 110,
  taxaPrefixada: null,
  carenciaDias: 0,
  taxas: "Sem taxa de administração",
  tributacao: "IR conforme prazo e regra do produto",
  rentabilidadePercentual: 12.5,
  valorMinimo: 100,
  nivelRisco: "BAIXO",
  liquidez: "DIARIA",
  diasLiquidez: 0,
  prazoDias: 365,
  ativo: true,
};

const investment = {
  id: "investimento-sprint5-001",
  usuarioId: investor.id,
  usuarioNome: investor.nome,
  usuarioEmail: investor.email,
  produtoId: product.id,
  nomeProduto: product.nome,
  tipoProduto: product.tipoProduto,
  status: "ATIVO",
  valorAplicado: 500,
  valorAtual: 525,
  dataAplicacao: "2026-11-25",
  dataVencimento: "2027-11-25",
  rentabilidadePercentual: product.rentabilidadePercentual,
  taxaContratada: 12.5,
  indexador: "CDI",
  carenciaDias: 0,
  liquidez: "DIARIA",
  nivelRisco: "BAIXO",
  bloqueado: false,
  falha: false,
  atualizadoEm: "2026-12-21T12:00:00-03:00",
};

const page = (content, totalPages = 1) => ({
  content,
  number: 0,
  size: content.length || 20,
  totalElements: content.length,
  totalPages,
  first: true,
  last: totalPages === 1,
});

let s5State;

function tokenFor(user) {
  const payload = {
    sub: user.email,
    email: user.email,
    nome: user.nome,
    perfilUsuario: user.perfilUsuario,
    perfilInvestidor: user.perfilInvestidor,
    permissoes: user.permissoes,
    authorities: user.permissoes,
    exp: Math.floor(Date.now() / 1000) + 3600,
  };
  return `e30.${btoa(JSON.stringify(payload))}.cypress-test-signature`;
}

function visitWithUser(path, user) {
  cy.visit(path, {
    onBeforeLoad(win) {
      win.localStorage.setItem("access_token", tokenFor(user));
    },
  });
}

function stubHeader(user) {
  if (user.perfilUsuario === "INVESTIDOR") {
    cy.intercept("GET", `${API}/saldo*`, { statusCode: 200, body: { saldoDisponivel: 2100 } }).as("s5Balance");
  }

  cy.intercept("GET", NOTIFICATIONS_UNREAD_URL, {
    statusCode: 200,
    body: { quantidade: 0 },
  }).as("s5NotificationCount");
  cy.intercept("GET", NOTIFICATIONS_PAGE_URL, {
    statusCode: 200,
    body: page([]),
  }).as("s5Notifications");
}

function simulationResponse() {
  return {
    id: "simulacao-sprint5-001",
    cenarios: [{
      produtoId: product.id,
      nomeProduto: product.nome,
      tipoProduto: product.tipoProduto,
      valorFinalBruto: 2353.83,
      valorFinalLiquido: 2353.83,
      rentabilidade: 6.99,
      liquidez: product.liquidez,
      nivelRisco: product.nivelRisco,
      evolucaoMensal: [1050, 1100, 1160, 1230, 1310, 1400, 1510, 1630, 1770, 1910, 2130, 2353.83],
      ranking: 1,
      destaque: "Mais adequado ao perfil conservador",
      valorInicial: 1000,
      aporteMensal: 100,
      prazoMeses: 12,
    }],
    origem: "MANUAL",
    perfil: "CONSERVADOR",
    fonteDados: "Catálogo local mockado do RendUP",
    tipoDado: "MOCKADO",
    dataReferencia: "2026-12-21T12:00:00-03:00",
    metodologia: "A taxa anual é convertida para uma taxa mensal equivalente.",
    limitacao: "Os dados são estimativas e não constituem recomendação.",
    disponivelParaDecisao: true,
  };
}

function prepararSimulacao(chatResponse) {
  stubHeader(investor);
  cy.intercept("GET", `${API}/produtos*`, { statusCode: 200, body: page([product]) }).as("s5Products");
  cy.intercept("POST", `${API}/simulacoes`, { statusCode: 201, body: simulationResponse() }).as("s5Simulation");
  cy.intercept("POST", `${API}/chat/ia`, chatResponse).as("s5Chat");
  cy.intercept("POST", `${API}/contratacao*`, { statusCode: 500, body: { erro: "Não deveria contratar" } }).as("s5UnexpectedContract");
  cy.intercept("POST", `${API}/investimentos/*/resgate`, { statusCode: 500, body: { erro: "Não deveria resgatar" } }).as("s5UnexpectedResgate");

  visitWithUser("/simulador", investor);
  cy.wait("@s5Products");
  cy.get(".btn-add-chip").should("be.visible").click();
  cy.contains("article.modal-product-card", product.nome).find(".btn-selecionar").click();
  cy.contains("button", "Simular").click();
  cy.wait("@s5Simulation");
  cy.get(".resultado-content").should("be.visible");
}

function job(tipo, status, itensProcessados, itensComFalha, id) {
  return {
    id,
    tipo,
    status,
    iniciadoEm: "2026-12-21T12:00:00-03:00",
    finalizadoEm: "2026-12-21T12:00:02-03:00",
    duracaoMs: 2000,
    itensProcessados,
    itensComFalha,
    falhas: status === "FALHA" ? "Produto indisponível durante o processamento." : null,
    mensagem: status === "FALHA" ? "Job concluído com falhas." : "Job concluído com sucesso.",
    usuarioExecutorId: admin.id,
    usuarioExecutorNome: admin.nome,
    reprocessamentoDeId: null,
  };
}

function stubJobs(initialHistory) {
  s5State.jobHistory = initialHistory;
  stubHeader(admin);
  cy.intercept("GET", `${API}/jobs*`, (request) => {
    request.reply({ statusCode: 200, body: page(s5State.jobHistory) });
  }).as("s5JobsHistory");
}

function stubAdminInvestments() {
  stubHeader(admin);
  cy.intercept("GET", `${API}/investimentos/admin*`, (request) => {
    s5State.adminInvestmentsCalls += 1;
    s5State.adminInvestmentsLastUrl = request.url;
    request.reply({ statusCode: 200, body: page([investment]) });
  }).as("s5AdminInvestments");
}

function capturarEvidenciaSemFalhar(nome) {
  const ignorarTimeoutDaCaptura = (erro) => {
    if (erro?.message?.includes("cy.screenshot() timed out")) {
      Cypress.removeListener("fail", ignorarTimeoutDaCaptura);
      Cypress.log({ name: "evidencia", message: `Captura ${nome} não concluída; cenário funcional preservado.` });
      return false;
    }
    Cypress.removeListener("fail", ignorarTimeoutDaCaptura);
    throw erro;
  };

  Cypress.on("fail", ignorarTimeoutDaCaptura);
  cy.screenshot(nome, { capture: "viewport", overwrite: true }).then(() => {
    Cypress.removeListener("fail", ignorarTimeoutDaCaptura);
  });
}

Before(() => {
  s5State = {
    jobHistory: [],
    adminInvestmentsCalls: 0,
    reprocessCalls: 0,
    adminInvestmentsLastUrl: "",
  };
  cy.clearCookies();
  cy.clearLocalStorage();
});

Given("que estou na tela de cadastro da Sprint 5", () => {
  cy.intercept("POST", `${API}/auth/registrar`, {
    statusCode: 201,
    body: { ...investor, id: "investidor-cadastrado-sprint5" },
  }).as("s5Register");
  cy.visit("/registro");
});

When("navego pelos campos usando apenas o teclado e envio dados válidos", () => {
  const campos = [
    ["#registro-nome", "Beatriz QA"],
    ["#registro-email", "beatriz.sprint5@example.test"],
    ["#registro-senha", "SenhaTeste123"],
    ["#registro-cpf", "32165498700"],
    ["#registro-telefone", "11999998888"],
    ["#registro-data-nascimento", "1992-08-15"],
    ["#registro-banco", "Banco QA"],
    ["#registro-agencia", "1234"],
    ["#registro-numero-conta", "1234567"],
  ];

  campos.forEach(([selector, value]) => {
    cy.get(selector).focus().should("be.focused").type(value);
    cy.press("Tab");
  });
  cy.get("#registro-perfil").focus().should("be.focused");
  cy.press("Tab");
  cy.get("#registro-submit").should("be.focused").click();
  cy.wait("@s5Register");
});

Then("o cadastro deve ser concluído com uma mensagem de sucesso", () => {
  cy.get('[role="status"]').should("contain.text", "Conta criada");
});

When("envio o formulário com um campo inválido", () => {
  cy.get("#registro-nome").type("Ana QA");
  cy.get("#registro-email").type("email-invalido");
  cy.get("#registro-submit").click();
});

Then("devo ver o campo inválido associado a uma mensagem clara", () => {
  cy.get("#registro-email").should("have.attr", "aria-invalid", "true");
  cy.get("#registro-email").should("have.attr", "aria-describedby", "registro-email-error");
  cy.get("#registro-email-error").should("contain.text", "Informe um e-mail válido.");
});

Then("os valores válidos já informados devem ser preservados", () => {
  cy.get("#registro-nome").should("have.value", "Ana QA");
});

Then("a API de cadastro da Sprint 5 não deve ser chamada", () => {
  cy.get("@s5Register.all").should("have.length", 0);
});

Given("que a simulação da Sprint 5 está pronta para o assistente", () => {
  prepararSimulacao({
    statusCode: 200,
    body: {
      resposta: "A simulação considera o prazo, o aporte e o risco do produto.",
      fallback: false,
      sugestoes: [],
      simulacaoAtualizada: null,
    },
  });
});

When("envio ao assistente da Sprint 5 a pergunta {string}", (pergunta) => {
  cy.get('input[aria-label="Pergunta para o assistente de IA"]').type(pergunta);
  cy.get(".assistente-input button").click();
  cy.wait("@s5Chat");
});

Then("devo ver uma resposta informativa e segura do assistente", () => {
  cy.get(".chat-texto-formatado").last().should("contain.text", "A simulação considera");
  cy.get(".chat-texto-formatado").should("not.contain.text", "gsk_").and("not.contain.text", "Bearer");
});

Then("nenhuma operação financeira deve ser executada pela IA", () => {
  cy.get("@s5UnexpectedContract.all").should("have.length", 0);
  cy.get("@s5UnexpectedResgate.all").should("have.length", 0);
});

Given("que o provedor de IA da Sprint 5 está indisponível", () => {
  prepararSimulacao({
    statusCode: 503,
    body: { erro: "Não foi possível consultar o assistente agora." },
  });
});

Then("devo ver uma mensagem de indisponibilidade compreensível", () => {
  cy.get(".chat-texto-formatado").last().invoke("text").should("match", /Erro interno no servidor|Não foi possível consultar o assistente agora|Tente novamente/);
});

Then("nenhuma chave ou credencial da aplicação deve ser exibida", () => {
  cy.get(".assistente-card").should("not.contain.text", "gsk_").and("not.contain.text", "Bearer");
  cy.get(".chat-texto-formatado").should("not.contain.text", "senha");
});

Then("a simulação deve continuar disponível após a falha da IA", () => {
  cy.get(".resultado-content").should("be.visible");
  cy.get("#metodologia-title").should("be.visible");
});

Given("que o administrador da Sprint 5 está na tela de jobs sem execuções anteriores", () => {
  stubJobs([]);
  visitWithUser("/admin/jobs", admin);
  cy.wait("@s5JobsHistory");
});

When("executo o job de valorização dos investimentos", () => {
  cy.intercept("POST", `${API}/jobs/VALORIZACAO`, (request) => {
    s5State.jobHistory = [job("VALORIZACAO", "CONCLUIDO", 3, 0, "job-sprint5-sucesso")];
    request.reply({ statusCode: 200, body: s5State.jobHistory[0] });
  }).as("s5RunValorizacao");
  cy.contains("button.job-action", "Valorizar investimentos").click();
  cy.wait("@s5RunValorizacao");
  cy.wait("@s5JobsHistory");
});

Then("devo ver o job concluído no histórico com a quantidade processada", () => {
  cy.get(".history-row").should("contain.text", "Valorizar investimentos").and("contain.text", "Concluído").and("contain.text", "3 processado(s)");
  cy.get('[role="status"]').should("contain.text", "Job concluído");
});

Given("que existe um job financeiro com falha parcial para reprocessar", () => {
  const failedJob = job("VALORIZACAO", "FALHA", 2, 1, "job-sprint5-falha");
  stubJobs([failedJob]);
  visitWithUser("/admin/jobs", admin);
  cy.wait("@s5JobsHistory");
});

When("solicito o reprocessamento do job financeiro", () => {
  cy.intercept("POST", `${API}/jobs/job-sprint5-falha/reprocessar`, (request) => {
    s5State.reprocessCalls += 1;
    const recovered = {
      ...job("VALORIZACAO", "CONCLUIDO", 1, 0, "job-sprint5-reprocessado"),
      reprocessamentoDeId: "job-sprint5-falha",
    };
    s5State.jobHistory = [s5State.jobHistory[0], recovered];
    request.reply({ statusCode: 200, body: recovered });
  }).as("s5ReprocessJob");
  cy.contains("button", "Reprocessar").click();
  cy.wait("@s5ReprocessJob");
  cy.wait("@s5JobsHistory");
});

Then("devo ver uma nova execução concluída sem duplicidade", () => {
  cy.get(".history-row").should("have.length", 2);
  cy.get(".history-row").eq(1).should("contain.text", "Concluído").and("contain.text", "1 processado(s)");
  expect(s5State.reprocessCalls).to.equal(1);
});

Then("o histórico deve preservar a execução que falhou", () => {
  cy.get(".history-row.failed").should("contain.text", "Falha");
  cy.get(".failure-detail").should("contain.text", "Produto indisponível");
});

Given("que o administrador da Sprint 5 possui investimentos disponíveis para consulta", () => {
  stubAdminInvestments();
  visitWithUser("/admin/investimentos", admin);
  cy.wait("@s5AdminInvestments");
});

When("aplico filtros administrativos de usuário, produto, status e situação", () => {
  cy.get("#consulta-usuario").type("Ana");
  cy.get("#consulta-produto").type("CDB");
  cy.get("#consulta-tipo").select("CDB");
  cy.get("#consulta-status").select("ATIVO");
  cy.get("#consulta-vencimento").type("2027-12-31");
  cy.get("#consulta-bloqueio").select("false");
  cy.get("#consulta-falha").select("false");
  cy.contains("button", "Consultar").click();
});

Then("devo ver a lista paginada de investimentos encontrada", () => {
  cy.wait("@s5AdminInvestments");
  cy.get("table").should("contain.text", investor.nome).and("contain.text", product.nome);
  cy.get(".page-indicator").should("contain.text", "Página 1 de 1");
});

Then("os filtros devem ser enviados para a API administrativa", () => {
  cy.get("@s5AdminInvestments.all").should("have.length", 2);
  expect(s5State.adminInvestmentsLastUrl).to.include("usuario=Ana");
  expect(s5State.adminInvestmentsLastUrl).to.include("nomeProduto=CDB");
  expect(s5State.adminInvestmentsLastUrl).to.include("tipoProduto=CDB");
  expect(s5State.adminInvestmentsLastUrl).to.include("status=ATIVO");
  expect(s5State.adminInvestmentsLastUrl).to.include("bloqueado=false");
  expect(s5State.adminInvestmentsLastUrl).to.include("falha=false");
});

Given("que o investidor da Sprint 5 não possui permissão administrativa", () => {
  stubHeader(investor);
  cy.intercept("GET", `${API}/usuarios/me`, { statusCode: 200, body: investor }).as("s5OwnProfile");
  cy.intercept("GET", `${API}/investimentos/admin*`, { statusCode: 403, body: { erro: "Acesso negado." } }).as("s5DeniedAdminInvestments");
});

When("tento acessar a visão administrativa de investimentos", () => {
  visitWithUser("/admin/investimentos", investor);
  cy.wait("@s5OwnProfile");
});

Then("devo ser redirecionado para uma área permitida", () => {
  cy.location("pathname").should("eq", "/perfil");
});

Then("a API administrativa não deve ser chamada", () => {
  cy.get("@s5DeniedAdminInvestments.all").should("have.length", 0);
});

Then("nenhum investimento de outro usuário deve ser exibido", () => {
  cy.get("body").should("not.contain.text", "Consulta de investimentos");
  cy.get("body").should("not.contain.text", product.nome);
});

Then("registro a evidência da Sprint 5 do caso {string}", (caseId) => {
  capturarEvidenciaSemFalhar(`release3-sprint5/${caseId}`);
});
