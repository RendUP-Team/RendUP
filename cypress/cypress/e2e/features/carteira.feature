# language: pt

@R3 @S4 @US-030
Funcionalidade: Visualizar resumo e evolução da carteira
  Como investidor
  Quero acompanhar o resumo e a evolução da minha carteira
  Para consultar minha posição financeira atualizada

  @smoke @regressao @e2e @investidor
  Cenário: CT-077 - Carteira exibe totais, evolução, distribuição e alertas
    Dado que o investidor da Sprint 4 possui saldo e investimentos
    Quando acesso a página da carteira da Sprint 4
    Então devo ver os totais do resumo financeiro
    E devo ver a evolução e a distribuição da carteira
    E devo ver os alertas aplicáveis da carteira
    E registro a evidência da Sprint 4 do caso "CT-077"

  @regressao @e2e @investidor
  Cenário: CT-078 - Carteira é atualizada após uma operação financeira válida
    Dado que a carteira da Sprint 4 possui um resumo inicial
    Quando atualizo a carteira após uma operação válida
    Então devo ver o resumo financeiro atualizado
    E os valores anteriores não devem ser duplicados
    E registro a evidência da Sprint 4 do caso "CT-078"
