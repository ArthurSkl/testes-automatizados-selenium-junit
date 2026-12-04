package com.arthurfrantz.qa.steps;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.arthurfrantz.qa.core.DriverFactory;
import com.arthurfrantz.qa.pages.CheckoutPage;
import com.arthurfrantz.qa.pages.OrderReceiptPage;
import com.arthurfrantz.qa.pages.StorefrontPage;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class CheckoutSteps {

    private CheckoutPage checkoutPage() {
        return new CheckoutPage(DriverFactory.getDriver());
    }

    @Dado("que avancei com 1 produto para a página de checkout")
    public void queAvanceiComUmProdutoParaAPaginaDeCheckout() {
        new StorefrontPage(DriverFactory.getDriver())
            .open()
            .openFirstAvailableProduct()
            .addToCart()
            .proceedToCheckout();
    }

    @Quando("tento confirmar o pedido sem preencher os dados obrigatórios")
    public void tentoConfirmarOPedidoSemPreencherOsDadosObrigatorios() {
        checkoutPage().clickConfirmOrder();
    }

    @Então("o envio deve ser bloqueado pela validação de campos obrigatórios permanecendo no checkout")
    public void oEnvioDeveSerBloqueadoPelaValidacaoDeCamposObrigatoriosPermanecendoNoCheckout() {
        CheckoutPage page = checkoutPage();
        assertTrue(page.isStillOnCheckout(), "Nao deveria sair da pagina de checkout.");
        assertTrue(page.isRequiredFieldMissing("chk-name"), "Campo #chk-name deveria acusar obrigatoriedade.");
        assertTrue(page.isRequiredFieldMissing("chk-email"), "Campo #chk-email deveria acusar obrigatoriedade.");
    }

    @Quando("aplico o cupom {string} no checkout")
    public void aplicoOCupomNoCheckout(String codigoCupom) {
        checkoutPage().applyCoupon(codigoCupom);
    }

    @Então("devo visualizar uma mensagem de erro informando que o cupom é inválido")
    public void devoVisualizarUmaMensagemDeErroInformandoQueOCupomEInvalido() {
        String toast = checkoutPage().waitErrorToastContaining("cupom");
        assertTrue(
            toast.toLowerCase().contains("cupom") && toast.toLowerCase().contains("inválido"),
            "Mensagem inesperada para cupom invalido: " + toast
        );
    }

    @Então("o resumo da compra não deve exibir desconto aplicado")
    public void oResumoDaCompraNaoDeveExibirDescontoAplicado() {
        assertFalse(
            checkoutPage().hasAnyDiscountApplied(),
            "Nao deveria haver linha de desconto aplicada para cupom invalido."
        );
    }

    @Quando("preencho os dados do comprador e endereço de entrega válidos")
    public void preenchoOsDadosDoCompradorEEnderecoDeEntregaValidos() {
        checkoutPage().fillCustomerAndAddress(
            "Cliente Selenium BDD",
            "selenium.bdd@teste.com",
            "(67) 99133-3349",
            "123.456.789-00",
            "Avenida Afonso Pena",
            "1500",
            "Centro",
            "Campo Grande"
        );
    }

    @Então("o desconto do cupom {string} deve ser exibido no resumo da compra")
    public void oDescontoDoCupomDeveSerExibidoNoResumoDaCompra(String codigoCupom) {
        assertTrue(
            checkoutPage().waitCouponDiscountVisible(codigoCupom),
            "Desconto do cupom " + codigoCupom + " nao apareceu no resumo."
        );
    }

    @Quando("seleciono pagamento via PIX e confirmo o pedido")
    public void selecionoPagamentoViaPixEConfirmoOPedido() {
        CheckoutPage page = checkoutPage();
        page.selectPixPayment();
        page.clickConfirmOrder();
    }

    @Então("devo ser redirecionado para o comprovante do pedido aguardando pagamento PIX")
    public void devoSerRedirecionadoParaOComprovanteDoPedidoAguardandoPagamentoPix() {
        OrderReceiptPage receipt = new OrderReceiptPage(DriverFactory.getDriver());
        receipt.waitUntilLoaded();
        assertTrue(receipt.getOrderNumberText().startsWith("Pedido #"), "Numero do pedido ausente.");
        assertTrue(receipt.getPaymentMethodText().contains("PIX"), "Forma de pagamento PIX ausente.");
        String body = receipt.getMainText();
        assertTrue(body.contains("Aguardando pagamento"), "Status 'Aguardando pagamento' ausente no recibo.");
        assertTrue(body.contains("Cliente Selenium BDD"), "Nome do comprador ausente no recibo.");
    }
}
