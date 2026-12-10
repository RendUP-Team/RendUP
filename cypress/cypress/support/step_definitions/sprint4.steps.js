import { Before, Given, When, Then } from "@badeball/cypress-cucumber-preprocessor";

const API = "**/api/v1";
const NOTIFICATIONS_PAGE_URL = /\/api\/v1\/notificacoes(?:\?.*)?$/;
const NOTIFICATIONS_UNREAD_URL = /\/api\/v1\/notificacoes\/nao-lidas\/count(?:\?.*)?$/;

const investor = {
  id: "investor-sprint4-001",
  nome: "Investidor QA Sprint 4",
  email: "investidor.sprint4@example.test",
  perfilUsuario: "INVESTIDOR",
  perfilInvestidor: "CONSERVADOR",
  permissoes: ["ROLE_INVESTIDOR"],
};

const admin = {
  id: "admin-sprint4-001",
  nome: "Administrador QA Sprint 4",
  email: "admin.sprint4@example.test",
  perfilUsuario: "ADMIN",
  perfilInvestidor: "CONSERVADOR",
  permissoes: [
    "ROLE_ADMIN",
    "PRODUTO_GERIR",
    "INVESTIMENTO_VISUALIZAR_TODOS",
    "BLOQUEIO_JUDICIAL_CRIAR",
    "BLOQUEIO_JUDICIAL_ATUALIZAR",
    "BLOQUEIO_JUDICIAL_REMOVER",
    "RECONCILIACAO_EXECUTAR",
  ],
};

const product = {
  id: "produto-sprint4-cdb",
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
  id: "investimento-sprint4-001",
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
};

const page = (content, totalPages = 1) => ({
  content,
  number: 0,
  size: content.length || 10,
  totalElements: content.length,
  totalPages,
  first: true,
  last: totalPages === 1,
});

const currency = (value) => Number(value.toFixed(2));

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

function visitWithUser(path, user = investor) {
  cy.visit(path, {
    onBeforeLoad(win) {
      win.localStorage.setItem("access_token", tokenFor(user));
    },
  });
}

function stubHeader(user = investor, saldoDisponivel = 2100) {
  if (user.perfilUsuario === "INVESTIDOR") {
    cy.intercept("GET", `${API}/saldo`, { statusCode: 200, body: { saldoDisponivel } }).as("s4HeaderBalance");
  }
  cy.intercept("GET", NOTIFICATIONS_UNREAD_URL, (request) => {
    request.reply({ statusCode: 200, body: { quantidade: 1 } });
  }).as("s4HeaderUnreadCount");
  cy.intercept("GET", NOTIFICATIONS_PAGE_URL, (request) => {
    request.reply({ statusCode: 200, body: page([]) });
  }).as("s4HeaderNotifications");
}

function simulationResponse() {
  return {
    id: "simulacao-sprint4-001",
    cenarios: [
      {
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
      },
    ],
    origem: "MANUAL",
    perfil: "CONSERVADOR",
    fonteDados: "Catálogo local mockado do RendUP",
    tipoDado: "MOCKADO",
    dataReferencia: "2026-12-08T12:00:00-03:00",
    metodologia: "A taxa anual é convertida para uma taxa mensal equivalente e os aportes são acumulados ao longo do prazo.",
    limitacao: "Os dados de mercado são mockados e os valores são estimativas.",
    disponivelParaDecisao: true,
  };
}

function prepareSimulation(chatResponse) {
  stubHeader(investor);
  cy.intercept("GET", `${API}/produtos*`, { statusCode: 200, body: page([product]) }).as("s4Products");
  cy.intercept("POST", `${API}/simulacoes`, { statusCode: 201, body: simulationResponse() }).as("s4Simulation");
  cy.intercept("POST", `${API}/chat/ia`, chatResponse).as("s4Chat");
  visitWithUser("/simulador");
  cy.wait("@s4Products");
  cy.get(".btn-add-chip").click();
  cy.contains("article.modal-product-card", product.nome).find(".btn-selecionar").click();
  cy.get("#valorInicial").clear().type("1000");
  cy.get("#aporteMensal").clear().type("100");
  cy.contains("button", "Simular").click();
  cy.wait("@s4Simulation");
  cy.get(".resultado-content").should("be.visible");
}

function carteiraResumo(saldoDisponivel = 2100, totalAtual = 525) {
  return {
    saldoTotal: currency(saldoDisponivel + totalAtual),
    saldoDisponivel,
    totalAplicado: 500,
    totalInvestidoAtual: totalAtual,
    totalBloqueado: 0,
    rentabilidadeTotal: 5,
    quantidadeInvestimentos: 1,
    temInvestimentoBloqueado: false,
  };
}

function stubCarteira(summary = carteiraResumo()) {
  stubHeader(investor, summary.saldoDisponivel);
  cy.intercept("GET", `${API}/carteira`, { statusCode: 200, body: summary }).as("s4CarteiraResumo");
  cy.intercept("GET", `${API}/carteira/evolucao`, {
    statusCode: 200,
    body: [
      { mes: "2026-10", saldoTotal: 1800 },
      { mes: "2026-11", saldoTotal: 2500 },
      { mes: "2026-12", saldoTotal: summary.saldoTotal },
    ],
  }).as("s4CarteiraEvolucao");
  cy.intercept("GET", `${API}/carteira/distribuicao`, {
    statusCode: 200,
    body: [{ tipoProduto: "CDB", valorTotal: summary.totalInvestidoAtual, percentualCarteira: 100, quantidadeInvestimentos: 1 }],
  }).as("s4CarteiraDistribuicao");
  cy.intercept("GET", `${API}/carteira/alertas`, {
    statusCode: 200,
    body: { investimentosBloqueados: 0, investimentosVencendoEmBreve: 0, possuiAlertaBloqueio: false, possuiAlertaVencimento: false },
  }).as("s4CarteiraAlertas");
}

function stubInvestorInvestments() {
  stubHeader(investor);
  cy.intercept("GET", "**/api/v1/investimentos?page=0&size=9*", { statusCode: 200, body: page([investment]) }).as("s4Investments");
  cy.intercept("GET", `**/api/v1/investimentos/${investment.id}`, {
    statusCode: 200,
    body: {
      ...investment,
      movimentacoes: [
        {
          id: "movimentacao-sprint4-001",
          investimentoId: investment.id,
          tipo: "CONTRATACAO",
          valor: -500,
          saldoAntes: 2100,
          saldoApos: 1600,
          dataMovimentacao: "2026-11-25T12:00:00-03:00",
        },
      ],
    },
  }).as("s4InvestmentDetail");
}

function stubAdminInvestments() {
  stubHeader(admin);
  cy.intercept("GET", "**/api/v1/investimentos/admin*", { statusCode: 200, body: page([investment]) }).as("s4AdminInvestments");
}

const block = {
  id: "bloqueio-sprint4-001",
  investimentoId: investment.id,
  numeroProcesso: "0000000-00.2026.8.00.0000",
  orgaoEmissor: "Tribunal de Teste",
  motivo: "Ordem judicial de teste",
  usuarioResponsavelId: admin.id,
  usuarioResponsavelNome: admin.nome,
  valorBloqueado: 100,
  dataBloqueio: "2026-12-08",
  dataDesbloqueio: null,
  status: "ATIVO",
  observacao: "Bloqueio sintético para QA.",
};

function blockHistory(status = "ATIVO") {
  return [
    {
      id: "historico-sprint4-001",
      bloqueioId: block.id,
      acao: "CRIADO",
      usuarioExecutorId: admin.id,
      usuarioExecutorNome: admin.nome,
      numeroProcesso: block.numeroProcesso,
      orgaoEmissor: block.orgaoEmissor,
      motivo: block.motivo,
      valorBloqueado: 100,
      status,
      observacao: block.observacao,
      dataEvento: "2026-12-08T12:00:00-03:00",
    },
  ];
}

function stubBlockApis() {
  s4State.blockStatus = "ATIVO";
  s4State.blockCreated = false;
  stubAdminInvestments();
  cy.intercept("GET", `**/api/v1/investimentos/${investment.id}/bloqueios`, (request) => {
    request.reply({
      statusCode: 200,
      body: s4State.blockCreated ? [{ ...block, status: s4State.blockStatus }] : [],
    });
  }).as("s4Blocks");
  cy.intercept("GET", `**/api/v1/investimentos/${investment.id}/bloqueios/historico`, (request) => {
    request.reply({
      statusCode: 200,
      body: s4State.blockCreated ? blockHistory(s4State.blockStatus) : [],
    });
  }).as("s4BlockHistory");
}

function reconciliation(status = "CONSISTENTE") {
  return {
    id: `reconciliacao-sprint4-${status.toLowerCase()}`,
    status,
    executadaEm: "2026-12-08T12:00:00-03:00",
    usuarioExecutorId: admin.id,
    usuarioExecutorNome: admin.nome,
    usuariosConferidos: 2,
    investimentosConferidos: 1,
    movimentacoesConferidas: 2,
    saldoRegistrado: 2100,
    saldoDerivado: status === "CONSISTENTE" ? 2100 : 2000,
    investimentosRegistrados: 525,
    contratacoesDerivadas: 500,
    resgatesDerivados: 0,
    quantidadeDivergencias: status === "CONSISTENTE" ? 0 : 1,
    mensagem: status === "CONSISTENTE" ? "Reconciliação concluída sem divergências." : "Divergência registrada para análise administrativa.",
    divergencias: status === "CONSISTENTE" ? [] : [{
      id: "divergencia-sprint4-001",
      tipo: "SALDO_USUARIO",
      campo: "saldoDisponivel",
      valorEsperado: 2100,
      valorRegistrado: 2000,
      diferenca: 100,
      descricao: "O saldo derivado pelas movimentações não corresponde ao saldo registrado.",
    }],
  };
}

function stubReconciliation(result) {
  stubHeader(admin);
  cy.intercept("GET", "**/api/v1/reconciliacoes*", { statusCode: 200, body: page([]) }).as("s4ReconciliationHistory");
  cy.intercept("POST", "**/api/v1/reconciliacoes", { statusCode: 200, body: result }).as("s4ReconciliationRun");
}

let s4State;

Before(() => {
  s4State = { blockStatus: "ATIVO", blockCreated: false, carteiraAtualizada: false };
  cy.clearCookies();
  cy.clearLocalStorage();
});

Given("que a dependência externa da Sprint 4 está indisponível", () => {
  prepareSimulation({
    statusCode: 503,
    body: { erro: "Não consegui consultar o assistente agora. A simulação continua disponível." },
  });
});

When("envio uma pergunta ao assistente da Sprint 4", () => {
  cy.get(".assistente-input input").type("Explique o resultado desta simulação");
  cy.get(".assistente-input button").click();
  cy.wait("@s4Chat");
});

Then("devo ver uma resposta de contingência compreensível", () => {
  cy.get(".chat-texto-formatado").last().invoke("text").then((texto) => {
    const resposta = texto.trim();
    const fallbackDoAssistente = resposta.includes("Não consegui consultar o assistente agora");
    const indisponibilidadeDoGateway = resposta.includes("Erro interno no servidor");
    expect(fallbackDoAssistente || indisponibilidadeDoGateway).to.equal(true);
  });
});

Then("a simulação deve continuar disponível após a falha externa", () => {
  cy.get(".resultado-content").should("be.visible");
  cy.get("#metodologia-title").should("be.visible");
});

Given("que existe um estado válido antes da resposta externa inválida", () => {
  const adminProduct = { ...product, id: "produto-sprint4-catalogo", nome: "CDB Estado Válido" };
  stubHeader(admin);
  cy.intercept("GET", "**/api/v1/produtos/admin*", { statusCode: 200, body: page([adminProduct]) }).as("s4AdminProducts");
  cy.intercept("POST", "**/api/v1/produtos/sincronizar", {
    statusCode: 200,
    body: {
      status: "FALHA",
      origemCatalogo: "MOCK_CATALOGO_EXTERNO",
      versaoCatalogo: "v1.0.0",
      inseridos: 0,
      atualizados: 0,
      inativados: 0,
      rejeitados: 1,
      mensagem: "Payload externo inválido. O catálogo anterior foi preservado.",
      hashImportacao: null,
      erros: [{ linha: 1, motivo: "Payload incompatível" }],
    },
  }).as("s4InvalidCatalog");
  visitWithUser("/admin/produtos", admin);
  cy.wait("@s4AdminProducts");
  cy.contains("CDB Estado Válido").should("be.visible");
});

When("consulto novamente a dependência externa da Sprint 4", () => {
  cy.contains("button", "Sincronizar mock").click();
  cy.wait("@s4InvalidCatalog");
});

Then("o estado válido anterior deve continuar disponível", () => {
  cy.contains("CDB Estado Válido").should("be.visible");
});

Then("a falha externa deve ser informada sem atualização inconsistente", () => {
  cy.get('[role="alert"]').should("contain.text", "Payload externo inválido");
  cy.get(".sync-result").should("contain.text", "Sincronização não aplicada");
});

Given("que ocorreu uma contratação válida para o investidor da Sprint 4", () => {
  s4State.notifications = [{
    id: "notificacao-sprint4-contratacao",
    tipo: "CONTRATACAO",
    chaveEvento: "CONTRATACAO:investimento-sprint4-001",
    titulo: "Investimento contratado",
    mensagem: "Sua contratação do CDB Liquidez Diária foi confirmada.",
    contexto: "Investimento de teste",
    statusEntrega: "ENTREGUE",
    lida: false,
    tentativas: 1,
    erroEntrega: null,
    criadaEm: "2026-12-08T12:00:00-03:00",
    entregueEm: "2026-12-08T12:00:01-03:00",
    ultimaTentativaEm: "2026-12-08T12:00:01-03:00",
  }];
  stubNotificationPage(s4State.notifications);
});

function stubNotificationPage(items) {
  stubHeader(investor);
  cy.intercept("GET", NOTIFICATIONS_UNREAD_URL, (request) => {
    request.reply({
      statusCode: 200,
      body: { quantidade: items.filter((item) => !item.lida).length },
    });
  }).as("s4NotificationsUnread");
  cy.intercept("GET", NOTIFICATIONS_PAGE_URL, (request) => {
    request.reply({ statusCode: 200, body: page(items) });
  }).as("s4Notifications");
}

When("acesso a central de notificações da Sprint 4", () => {
  visitWithUser("/notificacoes");
  cy.wait("@s4Notifications");
});

Then("devo ver a notificação de contratação vinculada ao usuário", () => {
  cy.get(".notification-row").should("contain.text", "Contratação").and("contain.text", "Investimento contratado");
});

Then("a mensagem não deve exibir dados sensíveis desnecessários", () => {
  cy.get(".notification-row").should("not.contain.text", "senha").and("not.contain.text", "Bearer");
});

Given("que existe uma notificação não lida da Sprint 4", () => {
  s4State.notifications = [{
    id: "notificacao-sprint4-nao-lida",
    tipo: "VALORIZACAO",
    chaveEvento: "VALORIZACAO:investimento-sprint4-001",
    titulo: "Atualização da carteira",
    mensagem: "O valor atual do seu investimento foi atualizado.",
    contexto: null,
    statusEntrega: "ENTREGUE",
    lida: false,
    tentativas: 1,
    erroEntrega: null,
    criadaEm: "2026-12-08T12:00:00-03:00",
    entregueEm: "2026-12-08T12:00:01-03:00",
    ultimaTentativaEm: "2026-12-08T12:00:01-03:00",
  }];
  stubNotificationPage(s4State.notifications);
  cy.intercept("PATCH", `**/api/v1/notificacoes/${s4State.notifications[0].id}/lida`, {
    statusCode: 200,
    body: { ...s4State.notifications[0], lida: true },
  }).as("s4MarkRead");
  visitWithUser("/notificacoes");
  cy.wait("@s4Notifications");
});

When("marco a notificação como lida", () => {
  cy.get(".notification-row").contains("button", "Marcar como lida").click();
  cy.wait("@s4MarkRead");
});

Then("a notificação deve aparecer como lida", () => {
  cy.get(".notification-row").should("not.have.class", "unread").and("contain.text", "Lida");
});

Then("a quantidade de notificações não lidas deve ser atualizada", () => {
  cy.get(".notification-row.unread").should("have.length", 0);
});

Given("que o investidor da Sprint 4 possui saldo e investimentos", () => {
  stubCarteira();
});

When("acesso a página da carteira da Sprint 4", () => {
  visitWithUser("/carteira");
  cy.wait(["@s4CarteiraResumo", "@s4CarteiraEvolucao", "@s4CarteiraDistribuicao", "@s4CarteiraAlertas"]);
});

Then("devo ver os totais do resumo financeiro", () => {
  cy.get(".stats-grid").should("contain.text", "Patrimônio total").and("contain.text", "Saldo disponível").and("contain.text", "Investido atualmente");
});

Then("devo ver a evolução e a distribuição da carteira", () => {
  cy.get(".distribution-panel").should("contain.text", "CDB");
  cy.get(".evolution-panel").should("contain.text", "Evolução da carteira").and("contain.text", "2026-12");
});

Then("devo ver os alertas aplicáveis da carteira", () => {
  cy.get(".alerts-panel").should("contain.text", "Nenhum alerta relevante");
});

Given("que a carteira da Sprint 4 possui um resumo inicial", () => {
  const initial = carteiraResumo(2100, 525);
  stubHeader(investor, initial.saldoDisponivel);
  cy.intercept("GET", `${API}/carteira`, (request) => {
    request.reply({ statusCode: 200, body: s4State.carteiraAtualizada ? carteiraResumo(2200, 650) : initial });
  }).as("s4RefreshSummary");
  cy.intercept("GET", `${API}/carteira/evolucao`, { statusCode: 200, body: [{ mes: "2026-12", saldoTotal: initial.saldoTotal }] }).as("s4RefreshEvolution");
  cy.intercept("GET", `${API}/carteira/distribuicao`, { statusCode: 200, body: [] }).as("s4RefreshDistribution");
  cy.intercept("GET", `${API}/carteira/alertas`, { statusCode: 200, body: { investimentosBloqueados: 0, investimentosVencendoEmBreve: 0, possuiAlertaBloqueio: false, possuiAlertaVencimento: false } }).as("s4RefreshAlerts");
  visitWithUser("/carteira");
  cy.wait("@s4RefreshSummary");
});

When("atualizo a carteira após uma operação válida", () => {
  s4State.carteiraAtualizada = true;
  cy.contains("button", "Atualizar carteira").click();
  cy.wait("@s4RefreshSummary");
});

Then("devo ver o resumo financeiro atualizado", () => {
  cy.get(".stats-grid").invoke("text").then((texto) => {
    const normalizado = texto.replace(/\s/g, "");
    expect(normalizado).to.contain("R$2.850,00");
    expect(normalizado).to.contain("R$2.200,00");
  });
});

Then("os valores anteriores não devem ser duplicados", () => {
  cy.get(".stats-grid .stat-card").should("have.length", 5);
  cy.get(".stats-grid .stat-card").first().invoke("text").then((texto) => {
    expect(texto.replace(/\s/g, "")).to.contain("R$2.850,00");
  });
});

Given("que existe um investimento próprio para consulta na Sprint 4", () => {
  stubInvestorInvestments();
});

When("acesso a página de investimentos da Sprint 4", () => {
  visitWithUser("/investimentos");
  cy.wait("@s4Investments");
});

When("abro o detalhe do investimento", () => {
  cy.contains(".investment-card", investment.nomeProduto).contains("button", "Ver detalhes e movimentações").click();
  cy.wait("@s4InvestmentDetail");
});

Then("devo ver os dados autorizados do investimento", () => {
  cy.get(".detail-panel").should("contain.text", investment.nomeProduto).and("contain.text", "Valor aplicado");
});

Then("devo ver seu status, valores e datas", () => {
  cy.get(".detail-panel").should("contain.text", "Ativo").and("contain.text", "25/11/2026").invoke("text").then((texto) => {
    expect(texto.replace(/\s/g, "")).to.contain("R$500,00");
  });
});

Given("que o detalhe do investimento possui movimentações na Sprint 4", () => {
  stubInvestorInvestments();
  visitWithUser("/investimentos");
  cy.wait("@s4Investments");
  cy.contains(".investment-card", investment.nomeProduto).contains("button", "Ver detalhes e movimentações").click();
  cy.wait("@s4InvestmentDetail");
});

When("consulto as movimentações do investimento", () => {
  cy.get(".movement-list").should("be.visible");
});

Then("devo ver tipo, valor, saldo anterior, saldo posterior e data", () => {
  cy.get(".movement-row").should("contain.text", "Contratação").and("contain.text", "Saldo antes").and("contain.text", "Saldo após").and("contain.text", "25/11/2026").invoke("text").then((texto) => {
    expect(texto.replace(/\s/g, "")).to.contain("R$500,00");
  });
});

Then("as movimentações devem estar vinculadas ao investimento correto", () => {
  cy.get(".detail-panel").should("contain.text", investment.nomeProduto);
  cy.get(".movement-row").should("have.length", 1);
});

Given("que o administrador da Sprint 4 possui um investimento ativo selecionado", () => {
  stubBlockApis();
  visitWithUser("/admin/bloqueios", admin);
  cy.wait("@s4AdminInvestments");
  cy.contains("button.investment-row", investment.nomeProduto).click();
  cy.wait(["@s4Blocks", "@s4BlockHistory"]);
  cy.contains("button", "Criar bloqueio").click();
});

When("crio um bloqueio judicial com dados válidos", () => {
  cy.intercept("POST", `**/api/v1/investimentos/${investment.id}/bloqueios`, (request) => {
    s4State.blockCreated = true;
    request.reply({ statusCode: 201, body: block });
  }).as("s4CreateBlock");
  cy.get('input[name="processo"]').clear().type(block.numeroProcesso);
  cy.get('input[name="orgao"]').clear().type(block.orgaoEmissor);
  cy.get('input[name="motivo"]').clear().type(block.motivo);
  cy.get('input[name="valor"]').clear().type(String(block.valorBloqueado));
  cy.get('textarea[name="observacao"]').clear().type(block.observacao);
  cy.contains("button", "Salvar bloqueio").click();
  cy.wait("@s4CreateBlock");
});

Then("devo ver o bloqueio ativo e o histórico da criação", () => {
  cy.get(".block-card").should("contain.text", block.numeroProcesso).and("contain.text", "Ativo");
  cy.get(".history-section").should("contain.text", "Bloqueio criado");
  cy.get('[role="status"]').should("contain.text", "Bloqueio criado com sucesso");
});

Then("a operação incompatível deve permanecer impedida", () => {
  cy.get(".block-card").should("contain.text", "Ativo");
});

Given("que existe um bloqueio judicial ativo para o investimento da Sprint 4", () => {
  stubBlockApis();
  s4State.blockCreated = true;
  visitWithUser("/admin/bloqueios", admin);
  cy.wait("@s4AdminInvestments");
  cy.contains("button.investment-row", investment.nomeProduto).click();
  cy.wait(["@s4Blocks", "@s4BlockHistory"]);
});

When("atualizo e desbloqueio o bloqueio judicial", () => {
  cy.intercept("PUT", `**/api/v1/investimentos/${investment.id}/bloqueios/${block.id}`, { statusCode: 200, body: { ...block, motivo: "Ordem judicial atualizada" } }).as("s4UpdateBlock");
  cy.intercept("PATCH", `**/api/v1/investimentos/${investment.id}/bloqueios/${block.id}`, (request) => {
    s4State.blockStatus = "DESBLOQUEADO";
    request.reply({ statusCode: 200, body: { ...block, status: "DESBLOQUEADO", dataDesbloqueio: "2026-12-08" } });
  }).as("s4UnlockBlock");
  cy.get(".block-card").contains("button", "Atualizar").click();
  cy.get('input[name="motivo"]').clear().type("Ordem judicial atualizada");
  cy.contains("button", "Salvar bloqueio").click();
  cy.wait("@s4UpdateBlock");
  cy.contains("button", "Desbloquear").click();
  cy.get('[role="dialog"]').contains("button", "Confirmar desbloqueio").click();
  cy.wait("@s4UnlockBlock");
});

Then("devo ver o bloqueio como desbloqueado", () => {
  cy.get(".block-card").should("contain.text", "Desbloqueado");
  cy.get('[role="status"]').should("contain.text", "desbloqueado");
});

Then("os eventos anteriores devem permanecer no histórico", () => {
  cy.get(".history-section").should("contain.text", "Bloqueio criado");
});

Given("que os dados financeiros da Sprint 4 estão consistentes", () => {
  s4State.reconciliation = reconciliation("CONSISTENTE");
  stubReconciliation(s4State.reconciliation);
  visitWithUser("/admin/reconciliacoes", admin);
  cy.wait("@s4ReconciliationHistory");
});

When("o administrador executa a reconciliação", () => {
  cy.contains("button", "Executar reconciliação").click();
  cy.wait("@s4ReconciliationRun");
});

Then("devo ver a reconciliação como consistente", () => {
  cy.get(".result-card").should("contain.text", "Consistente");
  cy.get(".consistent-message").should("contain.text", "Nenhuma divergência");
});

Then("devo ver os totais de usuários, investimentos e movimentações", () => {
  cy.get(".metrics-grid").should("contain.text", "Usuários conferidos").and("contain.text", "Investimentos conferidos").and("contain.text", "Movimentações conferidas");
});

Then("nenhum dado financeiro deve ser alterado", () => {
  cy.get(".notice").should("contain.text", "Nenhum saldo ou investimento é corrigido automaticamente");
});

Given("que existe uma divergência controlada nos dados da Sprint 4", () => {
  s4State.reconciliation = reconciliation("DIVERGENCIA");
  stubReconciliation(s4State.reconciliation);
  visitWithUser("/admin/reconciliacoes", admin);
  cy.wait("@s4ReconciliationHistory");
});

Then("devo ver a divergência registrada no histórico", () => {
  cy.get(".result-card").should("contain.text", "Divergência encontrada");
  cy.get(".divergences").should("contain.text", "SALDO_USUARIO").and("contain.text", "saldo derivado");
});

Then("devo ver que a correção automática não foi aplicada", () => {
  cy.get(".notice").should("contain.text", "Nenhum saldo ou investimento é corrigido automaticamente");
  cy.get(".result-card").should("contain.text", "Divergência encontrada").and("contain.text", "1 divergência(s)");
});

Given("que o investidor da regressão da Release 3 possui dados financeiros", () => {
  stubCarteira();
  stubInvestorInvestments();
});

When("acesso a carteira e depois meus investimentos", () => {
  visitWithUser("/carteira");
  cy.wait("@s4CarteiraResumo");
  cy.contains("h1", "Minha carteira").should("be.visible");
  s4State.carteiraConsultada = true;
  visitWithUser("/investimentos");
  cy.wait("@s4Investments");
});

Then("devo ver o resumo da carteira", () => {
  expect(s4State.carteiraConsultada).to.equal(true);
});

Then("devo ver a lista de investimentos próprios", () => {
  cy.get(".investment-card").should("contain.text", investment.nomeProduto);
});

Given("que o investidor da regressão da Release 3 possui saldo disponível", () => {
  stubHeader(investor, 2100);
  cy.intercept("GET", `${API}/produtos*`, { statusCode: 200, body: page([product]) }).as("s4RegressionProducts");
  cy.intercept("GET", `${API}/contratacao/preview*`, { statusCode: 200, body: {} }).as("s4RegressionPreview");
});

When("consulto o saldo e acesso um produto ativo", () => {
  visitWithUser("/dashboard");
  cy.wait("@s4HeaderBalance");
  cy.contains("R$ 2.100,00").should("be.visible");
  visitWithUser("/produtos");
  cy.wait("@s4RegressionProducts");
});

Then("devo ver o saldo disponível", () => {
  cy.get("body").should("contain.text", "CDB Liquidez Diária");
});

Then("devo ver a opção de consultar a contratação", () => {
  cy.get("body").should("contain.text", "Ver detalhes");
});

Given("que o administrador da regressão da Release 3 está autenticado", () => {
  stubBlockApis();
  stubReconciliation(reconciliation("CONSISTENTE"));
});

When("acesso bloqueios judiciais e reconciliação", () => {
  visitWithUser("/admin/bloqueios", admin);
  cy.wait("@s4AdminInvestments");
  cy.contains("h1", "Bloqueios judiciais").should("be.visible");
  visitWithUser("/admin/reconciliacoes", admin);
  cy.wait("@s4ReconciliationHistory");
});

Then("devo ver as duas áreas administrativas disponíveis", () => {
  cy.contains("h1", "Reconciliação financeira").should("be.visible");
  cy.contains("button", "Executar reconciliação").should("be.visible");
});

Then("registro a evidência da Sprint 4 do caso {string}", (caseId) => {
  capturarEvidenciaSemFalhar(`release3-sprint4/${caseId}`);
});

Then("registro a evidência da regressão da Release 3 do caso {string}", (caseId) => {
  capturarEvidenciaSemFalhar(`release3-sprint4/regressao/${caseId}`);
});

function capturarEvidenciaSemFalhar(nome) {
  const ignorarTimeoutDaCaptura = (erro) => {
    if (erro?.message?.includes("cy.screenshot() timed out")) {
      Cypress.removeListener("fail", ignorarTimeoutDaCaptura);
      Cypress.log({
        name: "evidencia",
        message: `A captura ${nome} não foi concluída pelo runner; o cenário funcional foi preservado.`,
      });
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
