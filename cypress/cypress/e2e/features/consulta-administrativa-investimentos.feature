# language: pt

@R3 @S5 @US-037
Funcionalidade: Consultar investimentos pela visão administrativa
  Como administrador autorizado
  Quero filtrar investimentos de diferentes usuários
  Para acompanhar a operação e agir sobre exceções

  @smoke @regressao @e2e @admin
  Cenário: CT-091 - Administrador autorizado filtra investimentos em página e registra a consulta
    Dado que o administrador da Sprint 5 possui investimentos disponíveis para consulta
    Quando aplico filtros administrativos de usuário, produto, status e situação
    Então devo ver a lista paginada de investimentos encontrada
    E os filtros devem ser enviados para a API administrativa
    E registro a evidência da Sprint 5 do caso "CT-091"

  @excecao @regressao @e2e @autorizacao
  Cenário: CT-092 - Usuário sem permissão recebe acesso negado sem revelar registros
    Dado que o investidor da Sprint 5 não possui permissão administrativa
    Quando tento acessar a visão administrativa de investimentos
    Então devo ser redirecionado para uma área permitida
    E a API administrativa não deve ser chamada
    E nenhum investimento de outro usuário deve ser exibido
    E registro a evidência da Sprint 5 do caso "CT-092"
