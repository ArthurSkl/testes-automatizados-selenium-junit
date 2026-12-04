# language: pt
@sacola @safe
Funcionalidade: Carrinho de compras e simulação de frete

  @smoke
  Cenário: Adicionar produto ao carrinho e atualizar quantidade e subtotal
    Dado que acesso a vitrine da loja
    Quando acesso o primeiro produto listado na vitrine
    E adiciono o produto ao carrinho
    Então a gaveta do carrinho deve exibir 1 item e um subtotal em reais
    Quando aumento a quantidade do primeiro item no carrinho
    Então a gaveta do carrinho deve exibir 2 itens e o subtotal deve dobrar

  Cenário: Remover item do carrinho e exibir estado vazio
    Dado que possuo 1 produto adicionado ao carrinho
    Quando removo o primeiro item do carrinho
    Então o carrinho deve exibir a mensagem de carrinho vazio

  Cenário: Simular opções de frete por CEP na página de detalhes do produto
    Dado que acesso a vitrine da loja
    Quando acesso o primeiro produto listado na vitrine
    E simulo o frete para o CEP "01310100"
    Então devo visualizar opções de entrega calculadas na página do produto
