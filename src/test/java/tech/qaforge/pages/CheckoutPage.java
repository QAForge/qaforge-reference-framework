package tech.qaforge.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import tech.qaforge.framework.ui.BasePage;

/** Checkout: customer information, overview and confirmation steps. */
public class CheckoutPage extends BasePage {

    public record Customer(String firstName, String lastName, String postalCode) {}

    public CheckoutPage(Page page) {
        super(page);
    }

    @Step("Enter customer data and continue")
    public CheckoutPage enterCustomer(Customer customer) {
        byTestId("firstName").fill(customer.firstName());
        byTestId("lastName").fill(customer.lastName());
        byTestId("postalCode").fill(customer.postalCode());
        byTestId("continue").click();
        return this;
    }

    public Locator total() {
        return byTestId("total-label");
    }

    @Step("Finish order")
    public CheckoutPage finish() {
        byTestId("finish").click();
        return this;
    }

    public Locator confirmationHeader() {
        return byTestId("complete-header");
    }
}
