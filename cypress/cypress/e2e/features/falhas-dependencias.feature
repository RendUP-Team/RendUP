# language: pt

@R3 @S4 @US-028
Funcionalidade: Tratar falhas de dependências externas
  Como investidor
  Quero receber uma resposta recuperável quando uma dependência externa falhar
  Para continuar consultando os dados válidos da plataforma

  @smoke @regressao @e2e @dependencia-externa
  Cenário: CT-073 - Falha externa com fallback ou indisponibilidade compreensível
    Dado que a dependência externa da Sprint 4 está indisponível
    Quando envio uma pergunta ao assistente da Sprint 4
    Então devo ver uma resposta de contingência compreensível
    E a simulação deve continuar disponível após a falha externa
    E registro a evidência da Sprint 4 do caso "CT-073"

  @regressao @e2e @dependencia-externa
  Cenário: CT-074 - Resposta externa inválida não substitui o último estado válido
    Dado que existe um estado válido antes da resposta externa inválida
    Quando consulto novamente a dependência externa da Sprint 4
    Então o estado válido anterior deve continuar disponível
    E a falha externa deve ser informada sem atualização inconsistente
    E registro a evidência da Sprint 4 do caso "CT-074"
