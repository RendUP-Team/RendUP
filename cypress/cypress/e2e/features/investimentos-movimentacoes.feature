# language: pt

@R3 @S4 @US-031
Funcionalidade: Consultar investimentos e movimentações
  Como investidor
  Quero consultar meus investimentos e suas movimentações
  Para acompanhar cada aplicação com seus valores e estados

  @smoke @regressao @e2e @investidor
  Cenário: CT-079 - Investidor consulta a própria lista e o detalhe de investimento
    Dado que existe um investimento próprio para consulta na Sprint 4
    Quando acesso a página de investimentos da Sprint 4
    E abro o detalhe do investimento
    Então devo ver os dados autorizados do investimento
    E devo ver seu status, valores e datas
    E registro a evidência da Sprint 4 do caso "CT-079"

  @regressao @api @investidor
  Cenário: CT-080 - Investidor consulta o histórico de movimentações do investimento
    Dado que o detalhe do investimento possui movimentações na Sprint 4
    Quando consulto as movimentações do investimento
    Então devo ver tipo, valor, saldo anterior, saldo posterior e data
    E as movimentações devem estar vinculadas ao investimento correto
    E registro a evidência da Sprint 4 do caso "CT-080"
