function makeUser() {
  const unique = `${Date.now()}${Math.floor(Math.random() * 10000)}`;
  const digits = unique.replace(/\D/g, "");
  return {
    nome: "Usuário QA Sprint 4",
    email: `qa-sprint4-${unique}@example.test`,
    senha: "SenhaTeste123",
    cpf: digits.slice(-11).padStart(11, "0"),
    telefone: "11987654321",
    dataNascimento: "1990-01-10",
    banco: "Banco QA",
    agencia: "1234",
    numeroConta: digits.slice(-7).padStart(7, "0"),
    perfilInvestidor: "CONSERVADOR",
  };
}

function register(user) {
  return cy.request({
    method: "POST",
    url: "/api/v1/auth/registrar",
    body: user,
    failOnStatusCode: false,
  });
}

function login(email, senha) {
  return cy.request({
    method: "POST",
    url: "/api/v1/auth/login",
    body: { email, senha },
    failOnStatusCode: false,
  });
}

function withToken(method, url, token, body, headers = {}) {
  return cy.request({
    method,
    url,
    ...(body === undefined ? {} : { body }),
    headers: { Authorization: `Bearer ${token}`, ...headers },
    failOnStatusCode: false,
  });
}

function withInvestorToken(callback) {
  const user = makeUser();
  return register(user)
    .then((registration) => {
      expect(registration.status, "cadastro do investidor").to.equal(201);
      return login(user.email, user.senha);
    })
    .then((response) => {
      expect(response.status, "login do investidor").to.equal(200);
      expect(response.body.accessToken).to.be.a("string").and.not.be.empty;
      return callback(response.body.accessToken, user);
    });
}

function withAdminToken(callback) {
  return cy.env(["adminEmail", "adminPassword"], { log: false }).then(
    ({ adminEmail, adminPassword }) => {
      expect(Boolean(adminEmail && adminPassword), "credenciais administrativas").to.equal(true);
      return login(adminEmail, adminPassword).then((response) => {
        expect(response.status, "login administrativo").to.equal(200);
        expect(response.body.accessToken).to.be.a("string").and.not.be.empty;
        return callback(response.body.accessToken);
      });
    },
  );
}

function getProducts() {
  return cy.request({
    method: "GET",
    url: "/api/v1/produtos?page=0&size=20",
  }).then((response) => {
    expect(response.status, "catálogo público").to.equal(200);
    expect(response.body.content).to.be.an("array").and.not.be.empty;
    return response.body.content;
  });
}

function chooseContractableProduct(products) {
  return products.find((item) => item.nivelRisco === "BAIXO" && Number(item.valorMinimo) <= 100)
    || products.find((item) => item.nivelRisco === "BAIXO")
    || products[0];
}

function createInvestment(callback) {
  return withInvestorToken((token, user) => {
    return getProducts().then((products) => {
      const product = chooseContractableProduct(products);
      const amount = Math.max(100, Number(product.valorMinimo || 100));
      return withToken("POST", "/api/v1/depositos", token, { valor: amount, confirmar: true }, {
        "Idempotency-Key": `qa-s4-deposito-${Date.now()}-${Math.random()}`,
      }).then((deposit) => {
        expect(deposit.status, "depósito para preparar o cenário").to.equal(200);
        return withToken("POST", "/api/v1/contratacao", token, {
          produtoFinanceiroId: product.id,
          valor: amount,
          confirmar: true,
        }, {
          "Idempotency-Key": `qa-s4-contratacao-${Date.now()}-${Math.random()}`,
        }).then((contract) => {
          expect(contract.status, "contratação para preparar o cenário").to.equal(201);
          expect(contract.body.investimentoId).to.be.a("string");
          return callback({ token, user, product, amount, investmentId: contract.body.investimentoId });
        });
      });
    });
  });
}

const hasAdminCredentials = Boolean(Cypress.expose("hasAdminCredentials"));
const adminTest = hasAdminCredentials ? it : it.skip;

describe("RendUP — Sprint 4 — API real", () => {
  it("US-028 — falha da dependência de IA retorna fallback sem quebrar a jornada", () => {
    withInvestorToken((token) => withToken("POST", "/api/v1/chat/ia", token, {
      mensagem: "Explique como interpretar esta simulação",
      perfil: "CONSERVADOR",
    }).then((response) => {
      expect(response.status).to.equal(200);
      expect(response.body.resposta).to.be.a("string").and.not.be.empty;
      if (response.body.fallback) {
        expect(response.body.resposta).to.match(/indisponível|não consegui|tente novamente/i);
      }
    }));
  });

  it("US-029 — contratação gera notificação para o próprio investidor", () => {
    createInvestment(({ token, investmentId }) => withToken("GET", "/api/v1/notificacoes?page=0&size=20", token).then((response) => {
      expect(response.status).to.equal(200);
      expect(response.body.content).to.be.an("array");
      const notification = response.body.content.find(
        (item) =>
          item.tipo === "CONTRATACAO" &&
          item.chaveEvento === `CONTRATACAO:${investmentId}`,
      );
      expect(notification, "notificação da contratação").to.exist;
      expect(notification.tipo).to.equal("CONTRATACAO");
      expect(notification.mensagem).not.to.match(/senha|bearer|access_token/i);
    }));
  });

  it("US-030 — carteira retorna resumo, evolução, distribuição e alertas", () => {
    withInvestorToken((token) => withToken("GET", "/api/v1/carteira", token).then((summary) => {
      expect(summary.status).to.equal(200);
      expect(summary.body).to.include.all.keys(
        "saldoTotal",
        "saldoDisponivel",
        "totalAplicado",
        "totalInvestidoAtual",
        "quantidadeInvestimentos",
      );
      return withToken("GET", "/api/v1/carteira/evolucao", token).then((evolution) => {
        expect(evolution.status).to.equal(200);
        expect(evolution.body).to.be.an("array");
        return withToken("GET", "/api/v1/carteira/distribuicao", token).then((distribution) => {
          expect(distribution.status).to.equal(200);
          expect(distribution.body).to.be.an("array");
          return withToken("GET", "/api/v1/carteira/alertas", token).then((alerts) => {
            expect(alerts.status).to.equal(200);
            expect(alerts.body).to.have.property("possuiAlertaBloqueio");
          });
        });
      });
    }));
  });

  it("US-031 — investidor consulta o próprio investimento e suas movimentações", () => {
    createInvestment(({ token, investmentId }) => withToken("GET", `/api/v1/investimentos/${investmentId}`, token).then((detail) => {
      expect(detail.status).to.equal(200);
      expect(detail.body.id).to.equal(investmentId);
      expect(detail.body).to.include.all.keys("status", "valorAplicado", "valorAtual", "dataAplicacao");
      return withToken("GET", `/api/v1/investimentos/${investmentId}/movimentacoes?page=0&size=20`, token).then((movements) => {
        expect(movements.status).to.equal(200);
        expect(movements.body.content).to.be.an("array").and.not.be.empty;
        expect(movements.body.content[0]).to.include.all.keys("tipo", "valor", "saldoAntes", "saldoApos", "dataMovimentacao");
      });
    }));
  });

  adminTest("US-032 — administrador cria, atualiza e desbloqueia bloqueio com histórico", () => {
    createInvestment(({ investmentId }) => withAdminToken((adminToken) => {
      const requestBody = {
        numeroProcesso: `0000000-00.2026.8.00.${String(Date.now()).slice(-4)}`,
        orgaoEmissor: "Tribunal de QA",
        motivo: "Ordem judicial de teste",
        valorBloqueado: 50,
        observacao: "Bloqueio criado pela suíte da Sprint 4",
      };
      return withToken("POST", `/api/v1/investimentos/${investmentId}/bloqueios`, adminToken, requestBody).then((created) => {
        expect(created.status).to.equal(201);
        expect(created.body.status).to.match(/ATIVO/i);
        const blockId = created.body.id;
        return withToken("GET", `/api/v1/investimentos/${investmentId}/bloqueios/historico`, adminToken).then((history) => {
          expect(history.status).to.equal(200);
          expect(history.body).to.be.an("array").and.not.be.empty;
          expect(history.body.some((event) => event.bloqueioId === blockId)).to.equal(true);
          return withToken("PUT", `/api/v1/investimentos/${investmentId}/bloqueios/${blockId}`, adminToken, {
            ...requestBody,
            motivo: "Ordem judicial atualizada",
          }).then((updated) => {
            expect(updated.status).to.equal(200);
            return withToken("PATCH", `/api/v1/investimentos/${investmentId}/bloqueios/${blockId}`, adminToken).then((unblocked) => {
              expect(unblocked.status).to.equal(200);
              expect(unblocked.body.status).to.match(/DESBLOQUEADO/i);
            });
          });
        });
      });
    }));
  });

  adminTest("US-033 — reconciliação é executada e registrada no histórico administrativo", () => {
    withAdminToken((token) => withToken("POST", "/api/v1/reconciliacoes", token).then((execution) => {
      expect(execution.status).to.equal(200);
      expect(execution.body.status).to.be.oneOf(["CONSISTENTE", "DIVERGENCIA"]);
      expect(execution.body).to.include.all.keys(
        "usuariosConferidos",
        "investimentosConferidos",
        "movimentacoesConferidas",
        "quantidadeDivergencias",
      );
      return withToken("GET", "/api/v1/reconciliacoes?page=0&size=10", token).then((history) => {
        expect(history.status).to.equal(200);
        expect(history.body.content.map((item) => item.id)).to.include(execution.body.id);
      });
    }));
  });
});
