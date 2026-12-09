# language: pt

@R3 @S4 @regressao
Funcionalidade: Regressão da Release 3
  Como equipe de QA
  Quero repetir os fluxos financeiros que sustentam a Sprint 4
  Para garantir que as novas funcionalidades não quebrem as anteriores

  @smoke @e2e @investidor
  Cenário: CT-REG-004 - Investidor acessa carteira e investimentos após autenticação
    Dado que o investidor da regressão da Release 3 possui dados financeiros
    Quando acesso a carteira e depois meus investimentos
    Então devo ver o resumo da carteira
    E devo ver a lista de investimentos próprios
    E registro a evidência da regressão da Release 3 do caso "CT-REG-004"

  @smoke @e2e @investidor
  Cenário: CT-REG-005 - Saldo e contratação continuam disponíveis para o investidor
    Dado que o investidor da regressão da Release 3 possui saldo disponível
    Quando consulto o saldo e acesso um produto ativo
    Então devo ver o saldo disponível
    E devo ver a opção de consultar a contratação
    E registro a evidência da regressão da Release 3 do caso "CT-REG-005"

  @smoke @e2e @admin
  Cenário: CT-REG-006 - Administrador continua acessando as áreas administrativas
    Dado que o administrador da regressão da Release 3 está autenticado
    Quando acesso bloqueios judiciais e reconciliação
    Então devo ver as duas áreas administrativas disponíveis
    E registro a evidência da regressão da Release 3 do caso "CT-REG-006"
