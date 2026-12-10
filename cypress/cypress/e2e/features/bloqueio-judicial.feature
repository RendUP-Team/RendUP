# language: pt

@R3 @S4 @US-032
Funcionalidade: Gerenciar bloqueio judicial e histórico
  Como administrador autorizado
  Quero controlar bloqueios judiciais e consultar seu histórico
  Para manter os impedimentos financeiros rastreáveis

  @smoke @regressao @e2e @admin
  Cenário: CT-081 - Administrador autorizado cria bloqueio judicial e registra histórico
    Dado que o administrador da Sprint 4 possui um investimento ativo selecionado
    Quando crio um bloqueio judicial com dados válidos
    Então devo ver o bloqueio ativo e o histórico da criação
    E a operação incompatível deve permanecer impedida
    E registro a evidência da Sprint 4 do caso "CT-081"

  @regressao @e2e @admin
  Cenário: CT-082 - Administrador atualiza e desbloqueia mantendo a trilha histórica
    Dado que existe um bloqueio judicial ativo para o investimento da Sprint 4
    Quando atualizo e desbloqueio o bloqueio judicial
    Então devo ver o bloqueio como desbloqueado
    E os eventos anteriores devem permanecer no histórico
    E registro a evidência da Sprint 4 do caso "CT-082"
