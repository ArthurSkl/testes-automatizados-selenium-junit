package com.arthurfrantz.qa.steps;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.arthurfrantz.qa.core.DriverFactory;
import com.arthurfrantz.qa.pages.ProductDetailPage;
import com.arthurfrantz.qa.pages.StorefrontPage;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class StorefrontSteps {

    private StorefrontPage storefrontPage() {
        return new StorefrontPage(DriverFactory.getDriver());
    }

    private ProductDetailPage productDetailPage() {
        return new ProductDetailPage(DriverFactory.getDriver());
    }

    @Dado("que acesso a vitrine da loja")
    public void queAcessoAVitrineDaLoja() {
        storefrontPage().open();
    }

    @Então("o título da página deve identificar a vitrine da loja")
    public void oTituloDaPaginaDeveIdentificarAVitrineDaLoja() {
        String title = storefrontPage().getPageTitle();
        assertTrue(
            title.matches("(?i).*(loja|erp|filial|vitrine|estoque).*"),
            "Titulo inesperado na vitrine: " + title
        );
    }

    @Então("devo visualizar ao menos {int} produto disponível na vitrine")
    public void devoVisualizarAoMenosProdutoDisponivelNaVitrine(int minimo) {
        int total = storefrontPage().getProductCardCount();
        assertTrue(
            total >= minimo,
            "Esperado ao menos " + minimo + " produto(s), mas foram exibidos " + total
        );
    }

    @Quando("busco pelo termo {string} na barra de pesquisa")
    public void buscoPeloTermoNaBarraDePesquisa(String termo) {
        storefrontPage().searchFor(termo);
    }

    @Então("devo visualizar resultados contendo {string} na vitrine")
    public void devoVisualizarResultadosContendoNaVitrine(String termo) {
        assertTrue(
            storefrontPage().hasProductMatching(termo),
            "Nenhum produto retornado para o termo: " + termo
        );
    }

    @Então("devo visualizar a mensagem de nenhum produto encontrado")
    public void devoVisualizarAMensagemDeNenhumProdutoEncontrado() {
        assertTrue(
            storefrontPage().isEmptyStateVisible(),
            "Mensagem de estado vazio nao foi exibida na vitrine."
        );
    }

    @Quando("clico em limpar todos os filtros")
    public void clicoEmLimparTodosOsFiltros() {
        storefrontPage().clearAllFilters();
    }

    @Quando("ordeno o catálogo por {string}")
    public void ordenoOCatalogoPor(String criterio) {
        storefrontPage().sortByLabel(criterio);
    }

    @Quando("acesso o primeiro produto listado na vitrine")
    public void acessoOPrimeiroProdutoListadoNaVitrine() {
        storefrontPage().openFirstAvailableProduct();
    }

    @Então("devo estar na página de detalhes do produto com estoque e botão de compra visíveis")
    public void devoEstarNaPaginaDeDetalhesDoProdutoComEstoqueEBotaoDeCompraVisiveis() {
        ProductDetailPage detail = productDetailPage();
        assertTrue(detail.isLoaded(), "Pagina de detalhes do produto nao carregou.");
        assertTrue(!detail.getProductTitle().isBlank(), "Titulo do produto esta vazio.");
        assertTrue(detail.isInStockVisible(), "Status 'Em estoque' nao esta visivel.");
        assertTrue(detail.isBuyButtonVisible(), "Botao 'Comprar agora' nao esta visivel.");
    }

    @Quando("simulo o frete para o CEP {string}")
    public void simuloOFreteParaOCep(String cep) {
        productDetailPage().simulateShipping(cep);
    }

    @Então("devo visualizar opções de entrega calculadas na página do produto")
    public void devoVisualizarOpcoesDeEntregaCalculadasNaPaginaDoProduto() {
        int quotes = productDetailPage().getShippingQuotesCount();
        assertTrue(
            quotes >= 1,
            "Esperado ao menos 1 opcao de frete calculada, encontrado: " + quotes
        );
    }
}
