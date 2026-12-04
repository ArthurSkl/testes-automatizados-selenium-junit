# language: pt
@checkout
Funcionalidade: Validações e finalização do checkout com cupom e PIX

  @safe
  Cenário: Bloquear envio do checkout quando campos obrigatórios estão vazios
    Dado que avancei com 1 produto para a página de checkout
    Quando tento confirmar o pedido sem preencher os dados obrigatórios
    Então o envio deve ser bloqueado pela validação de campos obrigatórios permanecendo no checkout

  @safe
  Cenário: Rejeitar cupom de desconto inválido no checkout
    Dado que avancei com 1 produto para a página de checkout
    Quando aplico o cupom "CUPOMINVALIDO99" no checkout
    Então devo visualizar uma mensagem de erro informando que o cupom é inválido
    E o resumo da compra não deve exibir desconto aplicado

  @e2e-write
  Cenário: Concluir pedido completo com cupom válido TESTE10 e pagamento PIX
    Dado que avancei com 1 produto para a página de checkout
    Quando preencho os dados do comprador e endereço de entrega válidos
    E aplico o cupom "TESTE10" no checkout
    Então o desconto do cupom "TESTE10" deve ser exibido no resumo da compra
    Quando seleciono pagamento via PIX e confirmo o pedido
    Então devo ser redirecionado para o comprovante do pedido aguardando pagamento PIX
