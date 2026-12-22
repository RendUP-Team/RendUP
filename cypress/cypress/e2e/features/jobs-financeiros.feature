# language: pt

@R3 @S5 @US-036
Funcionalidade: Executar e reprocessar jobs financeiros com segurança
  Como administrador da plataforma
  Quero executar e acompanhar jobs financeiros
  Para atualizar investimentos sem duplicidade e manter o histórico operacional

  @smoke @regressao @e2e @admin
  Cenário: CT-089 - Administrador executa job financeiro e consulta o histórico da execução
    Dado que o administrador da Sprint 5 está na tela de jobs sem execuções anteriores
    Quando executo o job de valorização dos investimentos
    Então devo ver o job concluído no histórico com a quantidade processada
    E registro a evidência da Sprint 5 do caso "CT-089"

  @excecao @regressao @e2e @admin
  Cenário: CT-090 - Falha parcial é reprocessada sem duplicar valores e registra nova execução
    Dado que existe um job financeiro com falha parcial para reprocessar
    Quando solicito o reprocessamento do job financeiro
    Então devo ver uma nova execução concluída sem duplicidade
    E o histórico deve preservar a execução que falhou
    E registro a evidência da Sprint 5 do caso "CT-090"
