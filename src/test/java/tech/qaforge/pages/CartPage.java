package tech.qaforge.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import tech.qaforge.framework.ui.BasePage;

public class CartPage extends BasePage {

    public CartPage(Page page) {
        super(page);
    }

    public Locator itemNames() {
        return byTestId("inventory-item-name");
    }

    @Step("Proceed to checkout")
    public CheckoutPage checkout() {
        byTestId("checkout").click();
        return new CheckoutPage(page);
    }
}
