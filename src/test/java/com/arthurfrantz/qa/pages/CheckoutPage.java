package com.arthurfrantz.qa.pages;

import com.arthurfrantz.qa.core.BasePage;
import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CheckoutPage extends BasePage {

    private static final By NAME_INPUT = By.id("chk-name");
    private static final By EMAIL_INPUT = By.id("chk-email");
    private static final By PHONE_INPUT = By.id("chk-phone");
    private static final By DOCUMENT_INPUT = By.id("chk-doc");
    private static final By STREET_INPUT = By.id("chk-street");
    private static final By NUMBER_INPUT = By.id("chk-number");
    private static final By DISTRICT_INPUT = By.id("chk-district");
    private static final By CITY_INPUT = By.id("chk-city");
    private static final By COUPON_INPUT = By.id("chk-coupon");
    private static final By APPLY_COUPON_BUTTON = By.xpath("//button[normalize-space()='Aplicar']");
    private static final By PIX_PAYMENT_BUTTON =
        By.xpath("//button[.//strong[normalize-space()='PIX Instantâneo']]");
    private static final By SUBMIT_ORDER_BUTTON =
        By.xpath("//button[@type='submit' and contains(normalize-space(), 'Confirmar e Finalizar Pedido')]");
    private static final By DISCOUNT_SUMMARY_LABEL =
        By.xpath("//span[starts-with(normalize-space(), 'Desconto (')]");
    private static final By ERROR_TOAST = By.cssSelector("[data-sonner-toast][data-type='error']");
    private static final By ANY_TOAST = By.cssSelector("[data-sonner-toast]");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilLoaded() {
        waitUrlContains("/checkout");
        waitVisible(NAME_INPUT);
    }

    public void fillCustomerAndAddress(
        String name,
        String email,
        String phone,
        String document,
        String street,
        String number,
        String district,
        String city
    ) {
        type(NAME_INPUT, name);
        type(EMAIL_INPUT, email);
        type(PHONE_INPUT, phone);
        type(DOCUMENT_INPUT, document);

        if (isPresentAndVisible(STREET_INPUT)) {
            type(STREET_INPUT, street);
            type(NUMBER_INPUT, number);
            type(DISTRICT_INPUT, district);
            type(CITY_INPUT, city);
        }
    }

    public void applyCoupon(String code) {
        type(COUPON_INPUT, code);
        click(APPLY_COUPON_BUTTON);
    }

    public boolean waitCouponDiscountVisible(String code) {
        By appliedLine = By.xpath("//span[normalize-space()='Desconto (" + code + ")']");
        return waitVisible(appliedLine).isDisplayed();
    }

    public boolean hasAnyDiscountApplied() {
        return !driver.findElements(DISCOUNT_SUMMARY_LABEL).isEmpty();
    }

    public String waitErrorToastContaining(String keyword) {
        String needle = keyword.toLowerCase(Locale.ROOT);
        return wait.until(d -> {
            for (WebElement toast : d.findElements(ERROR_TOAST)) {
                String text = toast.getText().trim();
                if (toast.isDisplayed() && text.toLowerCase(Locale.ROOT).contains(needle)) {
                    return text;
                }
            }
            for (WebElement toast : d.findElements(ANY_TOAST)) {
                String text = toast.getText().trim();
                if (toast.isDisplayed() && text.toLowerCase(Locale.ROOT).contains(needle)) {
                    return text;
                }
            }
            return null;
        });
    }

    public void selectPixPayment() {
        click(PIX_PAYMENT_BUTTON);
    }

    public void clickConfirmOrder() {
        click(SUBMIT_ORDER_BUTTON);
    }

    public boolean isRequiredFieldMissing(String elementId) {
        Object result = ((JavascriptExecutor) driver).executeScript(
            "const el = document.getElementById(arguments[0]); return Boolean(el && el.validity && el.validity.valueMissing);",
            elementId
        );
        return Boolean.TRUE.equals(result);
    }

    public boolean isStillOnCheckout() {
        return driver.getCurrentUrl().contains("/checkout");
    }
}
