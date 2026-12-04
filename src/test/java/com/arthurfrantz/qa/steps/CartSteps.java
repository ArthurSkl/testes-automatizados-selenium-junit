package com.arthurfrantz.qa.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.arthurfrantz.qa.core.DriverFactory;
import com.arthurfrantz.qa.pages.CartDrawerPage;
import com.arthurfrantz.qa.pages.ProductDetailPage;
import com.arthurfrantz.qa.pages.StorefrontPage;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class CartSteps {

    private long initialSubtotalCents;

    private CartDrawerPage cartDrawer() {
        return new CartDrawerPage(DriverFactory.getDriver());
    }

    @Dado("que possuo 1 produto adicionado ao carrinho")
    public void quePossuoUmProdutoAdicionadoAoCarrinho() {
        new StorefrontPage(DriverFactory.getDriver())
            .open()
            .openFirstAvailableProduct()
            .addToCart();
    }

    @Quando("adiciono o produto ao carrinho")
    public void adicionoOProdutoAoCarrinho() {
        new ProductDetailPage(DriverFactory.getDriver()).addToCart();
    }

    @Então("a gaveta do carrinho deve exibir {int} item e um subtotal em reais")
    public void aGavetaDoCarrinhoDeveExibirItemEUmSubtotalEmReais(int quantidadeEsperada) {
        CartDrawerPage drawer = cartDrawer();
        drawer.waitUntilOpen();
        assertEquals(quantidadeEsperada, drawer.getFirstItemQuantity());
        String subtotal = drawer.getSubtotalText();
        assertTrue(subtotal.contains("R$"), "Subtotal sem formatacao BRL: " + subtotal);
        initialSubtotalCents = drawer.getSubtotalCents();
        assertTrue(initialSubtotalCents > 0, "Subtotal deve ser maior que zero.");
    }

    @Quando("aumento a quantidade do primeiro item no carrinho")
    public void aumentoAQuantidadeDoPrimeiroItemNoCarrinho() {
        cartDrawer().increaseFirstItemQuantity();
    }

    @Então("a gaveta do carrinho deve exibir {int} itens e o subtotal deve dobrar")
    public void aGavetaDoCarrinhoDeveExibirItensEOSubtotalDeveDobrar(int quantidadeEsperada) {
        CartDrawerPage drawer = cartDrawer();
        assertEquals(quantidadeEsperada, drawer.getFirstItemQuantity());
        assertTrue(
            drawer.getHeaderText().contains("(" + quantidadeEsperada + " itens)"),
            "Cabecalho do carrinho inesperado: " + drawer.getHeaderText()
        );
        assertEquals(
            initialSubtotalCents * 2L,
            drawer.getSubtotalCents(),
            "Subtotal apos dobrar a quantidade nao bate em centavos."
        );
    }

    @Quando("removo o primeiro item do carrinho")
    public void removoOPrimeiroItemDoCarrinho() {
        cartDrawer().removeFirstItem();
    }

    @Então("o carrinho deve exibir a mensagem de carrinho vazio")
    public void oCarrinhoDeveExibirAMensagemDeCarrinhoVazio() {
        assertTrue(
            cartDrawer().isEmptyCartVisible(),
            "Mensagem 'Seu carrinho esta vazio' nao foi exibida."
        );
    }
}
