package tech.qaforge.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import java.util.List;
import tech.qaforge.framework.ui.BasePage;

public class InventoryPage extends BasePage {

    public enum SortOrder {
        NAME_ASC("az", "Name (A to Z)"),
        NAME_DESC("za", "Name (Z to A)"),
        PRICE_ASC("lohi", "Price (low to high)"),
        PRICE_DESC("hilo", "Price (high to low)");

        private final String value;
        private final String label;

        SortOrder(String value, String label) {
            this.value = value;
            this.label = label;
        }
    }

    public InventoryPage(Page page) {
        super(page);
    }

    public Locator title() {
        return byTestId("title");
    }

    public Locator items() {
        return byTestId("inventory-item");
    }

    public Locator cartBadge() {
        return byTestId("shopping-cart-badge");
    }

    @Step("Add product '{productSlug}' to cart")
    public InventoryPage addToCart(String productSlug) {
        byTestId("add-to-cart-" + productSlug).click();
        return this;
    }

    @Step("Sort products: {order}")
    public InventoryPage sortBy(SortOrder order) {
        byTestId("product-sort-container").selectOption(order.value);
        // Synchronise on the UI state instead of sleeping: the active option label changes after re-render.
        byTestId("active-option")
                .filter(new Locator.FilterOptions().setHasText(order.label))
                .waitFor();
        return this;
    }

    /** Prices in the order they are displayed. */
    public List<Double> displayedPrices() {
        return byTestId("inventory-item-price").allTextContents().stream()
                .map(text -> Double.parseDouble(text.replace("$", "").trim()))
                .toList();
    }

    @Step("Open cart")
    public CartPage openCart() {
        byTestId("shopping-cart-link").click();
        return new CartPage(page);
    }
}
