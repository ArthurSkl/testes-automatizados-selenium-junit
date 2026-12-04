# language: pt
@vitrine @safe
Funcionalidade: Navegação, busca e filtros da vitrine do e-commerce

  @smoke
  Cenário: Carregar a vitrine oficial com catálogo ativo
    Dado que acesso a vitrine da loja
    Então o título da página deve identificar a vitrine da loja
    E devo visualizar ao menos 1 produto disponível na vitrine

  Esquema do Cenário: Buscar produtos existentes por termo no catálogo
    Dado que acesso a vitrine da loja
    Quando busco pelo termo "<termo>" na barra de pesquisa
    Então devo visualizar resultados contendo "<termo>" na vitrine

    Exemplos:
      | termo  |
      | Radeon |
      | Ryzen  |
      | SSD    |

  Cenário: Exibir estado vazio ao buscar termo inexistente e restaurar catálogo ao limpar filtros
    Dado que acesso a vitrine da loja
    Quando busco pelo termo "ProdutoInexistenteXYZ999" na barra de pesquisa
    Então devo visualizar a mensagem de nenhum produto encontrado
    Quando clico em limpar todos os filtros
    Então devo visualizar ao menos 1 produto disponível na vitrine

  Cenário: Ordenar catálogo por menor preço e abrir página de detalhes do produto
    Dado que acesso a vitrine da loja
    Quando ordeno o catálogo por "Menor preço"
    E acesso o primeiro produto listado na vitrine
    Então devo estar na página de detalhes do produto com estoque e botão de compra visíveis
