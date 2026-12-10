# language: pt

@R3 @S4 @US-029
Funcionalidade: Notificar eventos relevantes da jornada
  Como investidor
  Quero acompanhar eventos relevantes da minha conta e carteira
  Para saber quando uma operação ou alteração foi confirmada

  @smoke @regressao @e2e @investidor
  Cenário: CT-075 - Contratação confirmada gera notificação vinculada ao investidor
    Dado que ocorreu uma contratação válida para o investidor da Sprint 4
    Quando acesso a central de notificações da Sprint 4
    Então devo ver a notificação de contratação vinculada ao usuário
    E a mensagem não deve exibir dados sensíveis desnecessários
    E registro a evidência da Sprint 4 do caso "CT-075"

  @regressao @e2e @investidor
  Cenário: CT-076 - Investidor visualiza e marca notificações como lidas
    Dado que existe uma notificação não lida da Sprint 4
    Quando marco a notificação como lida
    Então a notificação deve aparecer como lida
    E a quantidade de notificações não lidas deve ser atualizada
    E registro a evidência da Sprint 4 do caso "CT-076"
