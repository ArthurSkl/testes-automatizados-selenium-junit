package com.arthurfrantz.qa.pages;

import com.arthurfrantz.qa.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailPage extends BasePage {

    private static final By PRODUCT_HEADING = By.cssSelector("main h1");
    private static final By IN_STOCK_BADGE = By.xpath("//span[normalize-space()='Em estoque']");
    private static final By BUY_NOW_BUTTON = By.xpath("//button[normalize-space()='Comprar agora']");
    private static final By ADD_TO_CART_BUTTON =
        By.xpath("//button[contains(normalize-space(), 'Adicionar ao carrinho')]");
    private static final By ZIP_INPUT = By.cssSelector("input[placeholder='CEP 00000-000']");
    private static final By CALCULATE_SHIPPING_BUTTON = By.xpath("//button[normalize-space()='Calcular']");
    private static final By SHIPPING_QUOTE_ITEMS =
        By.xpath("//li[contains(., 'dias úteis') or contains(., 'Retirada imediata')]");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        waitUrlContains("/produto/");
        return waitVisible(PRODUCT_HEADING).isDisplayed();
    }

    public String getProductTitle() {
        return waitVisible(PRODUCT_HEADING).getText().trim();
    }

    public boolean isInStockVisible() {
        return waitVisible(IN_STOCK_BADGE).isDisplayed();
    }

    public boolean isBuyButtonVisible() {
        return waitVisible(BUY_NOW_BUTTON).isDisplayed();
    }

    public CartDrawerPage addToCart() {
        click(ADD_TO_CART_BUTTON);
        CartDrawerPage drawer = new CartDrawerPage(driver);
        drawer.waitUntilOpen();
        return drawer;
    }

    public void simulateShipping(String zipCode) {
        type(ZIP_INPUT, zipCode);
        click(CALCULATE_SHIPPING_BUTTON);
        waitAllPresent(SHIPPING_QUOTE_ITEMS);
    }

    public int getShippingQuotesCount() {
        return driver.findElements(SHIPPING_QUOTE_ITEMS).size();
    }
}
