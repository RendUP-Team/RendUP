# language: pt

@R3 @S5 @US-034
Funcionalidade: Tornar formulários acessíveis e compreensíveis
  Como investidor ou administrador
  Quero preencher e corrigir formulários com teclado e mensagens claras
  Para concluir minhas tarefas independentemente da forma de navegação

  @smoke @regressao @e2e @acessibilidade
  Cenário: CT-085 - Usuário navega e conclui formulário crítico somente com teclado
    Dado que estou na tela de cadastro da Sprint 5
    Quando navego pelos campos usando apenas o teclado e envio dados válidos
    Então o cadastro deve ser concluído com uma mensagem de sucesso
    E registro a evidência da Sprint 5 do caso "CT-085"

  @excecao @regressao @e2e @acessibilidade
  Cenário: CT-086 - Campo obrigatório inválido exibe erro associado e preserva valores válidos
    Dado que estou na tela de cadastro da Sprint 5
    Quando envio o formulário com um campo inválido
    Então devo ver o campo inválido associado a uma mensagem clara
    E os valores válidos já informados devem ser preservados
    E a API de cadastro da Sprint 5 não deve ser chamada
    E registro a evidência da Sprint 5 do caso "CT-086"
