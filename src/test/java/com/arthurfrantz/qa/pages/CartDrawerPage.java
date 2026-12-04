package com.arthurfrantz.qa.pages;

import com.arthurfrantz.qa.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartDrawerPage extends BasePage {

    private static final By DRAWER = By.cssSelector("aside[role='dialog'][aria-label='Carrinho de compras']");
    private static final By DRAWER_TITLE = By.cssSelector("aside[role='dialog'] h2");
    private static final By EMPTY_CART_MESSAGE =
        By.xpath("//aside[@role='dialog']//p[normalize-space()='Seu carrinho está vazio']");
    private static final By FIRST_ITEM_QTY =
        By.xpath("(//aside[@role='dialog']//ul//li)[1]//button[@aria-label='Diminuir quantidade']/following-sibling::span[1]");
    private static final By FIRST_INCREASE_QTY_BUTTON =
        By.xpath("(//aside[@role='dialog']//button[@aria-label='Aumentar quantidade'])[1]");
    private static final By FIRST_REMOVE_ITEM_BUTTON =
        By.xpath("(//aside[@role='dialog']//button[@aria-label='Remover item'])[1]");
    private static final By SUBTOTAL_VALUE =
        By.xpath("//aside[@role='dialog']//span[normalize-space()='Subtotal']/following-sibling::span[1]");
    private static final By CHECKOUT_LINK =
        By.cssSelector("aside[role='dialog'] a[href*='/checkout']");

    public CartDrawerPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilOpen() {
        waitVisible(DRAWER);
    }

    public String getHeaderText() {
        return waitVisible(DRAWER_TITLE).getText().trim();
    }

    public int getFirstItemQuantity() {
        return Integer.parseInt(waitVisible(FIRST_ITEM_QTY).getText().trim());
    }

    public String getSubtotalText() {
        return waitVisible(SUBTOTAL_VALUE).getText().trim();
    }

    public long getSubtotalCents() {
        return parseBrlToCents(getSubtotalText());
    }

    public void increaseFirstItemQuantity() {
        int previousQty = getFirstItemQuantity();
        click(FIRST_INCREASE_QTY_BUTTON);
        wait.until(d -> getFirstItemQuantity() == previousQty + 1);
    }

    public void removeFirstItem() {
        click(FIRST_REMOVE_ITEM_BUTTON);
    }

    public boolean isEmptyCartVisible() {
        return waitVisible(EMPTY_CART_MESSAGE).isDisplayed();
    }

    public CheckoutPage proceedToCheckout() {
        click(CHECKOUT_LINK);
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.waitUntilLoaded();
        return checkoutPage;
    }
}
