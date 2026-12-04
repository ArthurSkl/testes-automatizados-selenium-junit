package com.arthurfrantz.qa.pages;

import com.arthurfrantz.qa.core.BasePage;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class OrderReceiptPage extends BasePage {

    private static final By ORDER_NUMBER_SPAN = By.xpath("//span[contains(normalize-space(), 'Pedido #')]");
    private static final By RECEIPT_HEADING = By.cssSelector("main h1");
    private static final By PAYMENT_METHOD_LABEL =
        By.xpath("//strong[contains(normalize-space(), 'Forma de pagamento:')]");
    private static final By MAIN_CONTENT = By.tagName("main");

    public OrderReceiptPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilLoaded() {
        WebDriverWait checkoutWait = new WebDriverWait(driver, Duration.ofSeconds(30));
        checkoutWait.until(ExpectedConditions.urlContains("/pedido/"));
        checkoutWait.until(ExpectedConditions.visibilityOfElementLocated(ORDER_NUMBER_SPAN));
    }

    public String getOrderNumberText() {
        return waitVisible(ORDER_NUMBER_SPAN).getText().trim();
    }

    public String getHeadingText() {
        return waitVisible(RECEIPT_HEADING).getText().trim();
    }

    public String getPaymentMethodText() {
        return waitVisible(PAYMENT_METHOD_LABEL).getText().trim();
    }

    public String getMainText() {
        return waitVisible(MAIN_CONTENT).getText();
    }
}
