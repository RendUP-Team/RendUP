# language: pt

@R3 @S4 @US-033
Funcionalidade: Reconciliar saldo, investimentos e movimentações
  Como administrador da plataforma
  Quero conferir saldos, investimentos e movimentações
  Para identificar divergências antes da visão do investidor

  @smoke @regressao @e2e @admin
  Cenário: CT-083 - Reconciliação consistente informa os totais conferidos
    Dado que os dados financeiros da Sprint 4 estão consistentes
    Quando o administrador executa a reconciliação
    Então devo ver a reconciliação como consistente
    E devo ver os totais de usuários, investimentos e movimentações
    E nenhum dado financeiro deve ser alterado
    E registro a evidência da Sprint 4 do caso "CT-083"

  @regressao @e2e @admin
  Cenário: CT-084 - Reconciliação registra divergência sem correção automática
    Dado que existe uma divergência controlada nos dados da Sprint 4
    Quando o administrador executa a reconciliação
    Então devo ver a divergência registrada no histórico
    E devo ver que a correção automática não foi aplicada
    E registro a evidência da Sprint 4 do caso "CT-084"
