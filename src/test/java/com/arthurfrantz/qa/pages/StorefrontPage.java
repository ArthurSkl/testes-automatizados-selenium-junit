package com.arthurfrantz.qa.pages;

import com.arthurfrantz.qa.config.TestConfig;
import com.arthurfrantz.qa.core.BasePage;
import java.util.List;
import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class StorefrontPage extends BasePage {

    private static final By SEARCH_INPUT = By.cssSelector("input[aria-label='Buscar produtos na loja']");
    private static final By SEARCH_BUTTON = By.cssSelector("button[aria-label='Pesquisar']");
    private static final By PRODUCT_CARDS = By.cssSelector("main article");
    private static final By SORT_SELECT = By.id("store-sort");
    private static final By CATALOG_HEADING = By.cssSelector("main h2");
    private static final By EMPTY_STATE_MESSAGE =
        By.xpath("//p[contains(normalize-space(), 'Não encontramos produtos com esses filtros')]");
    private static final By CLEAR_FILTERS_BUTTON =
        By.xpath("//button[normalize-space()='Limpar todos os filtros']");

    public StorefrontPage(WebDriver driver) {
        super(driver);
    }

    public StorefrontPage open() {
        driver.get(TestConfig.storefrontUrl());
        waitVisible(SEARCH_INPUT);
        waitAllPresent(PRODUCT_CARDS);
        return this;
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public int getProductCardCount() {
        return driver.findElements(PRODUCT_CARDS).size();
    }

    public void searchFor(String term) {
        type(SEARCH_INPUT, term);
        click(SEARCH_BUTTON);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(CATALOG_HEADING, "Resultados para"));
    }

    public boolean hasProductMatching(String term) {
        String needle = term.toLowerCase(Locale.ROOT);
        List<WebElement> cards = waitAllPresent(PRODUCT_CARDS);
        return cards.stream().anyMatch(card -> card.getText().toLowerCase(Locale.ROOT).contains(needle));
    }

    public boolean isEmptyStateVisible() {
        return waitVisible(EMPTY_STATE_MESSAGE).isDisplayed();
    }

    public void clearAllFilters() {
        click(CLEAR_FILTERS_BUTTON);
        waitAllPresent(PRODUCT_CARDS);
    }

    public void sortByLabel(String visibleText) {
        WebElement selectElement = waitVisible(SORT_SELECT);
        scrollIntoView(selectElement);
        new Select(selectElement).selectByVisibleText(visibleText);
        waitAllPresent(PRODUCT_CARDS);
    }

    public ProductDetailPage openFirstAvailableProduct() {
        List<WebElement> cards = waitAllPresent(PRODUCT_CARDS);
        for (WebElement card : cards) {
            if (!card.getText().contains("Esgotado")) {
                WebElement link = card.findElement(By.cssSelector("a[href*='/produto/']"));
                clickElement(link);
                waitUrlContains("/produto/");
                return new ProductDetailPage(driver);
            }
        }
        throw new IllegalStateException("Nenhum produto disponivel em estoque encontrado na vitrine.");
    }
}
