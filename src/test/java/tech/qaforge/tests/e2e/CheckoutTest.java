package tech.qaforge.tests.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tech.qaforge.framework.annotations.E2ETest;
import tech.qaforge.framework.config.TestConfig;
import tech.qaforge.framework.data.TestData;
import tech.qaforge.pages.CheckoutPage.Customer;
import tech.qaforge.pages.InventoryPage;
import tech.qaforge.pages.LoginPage;

@E2ETest
@Epic("Demo shop")
@Feature("Checkout")
class CheckoutTest {

    private final TestConfig config = TestConfig.get();

    @BeforeEach
    void reportSeed() {
        TestData.reportSeed();
    }

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Customer buys a product end to end (critical path)")
    void customerCompletesPurchase(Page page) {
        var faker = TestData.faker();
        var customer = new Customer(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.address().zipCode());

        InventoryPage inventory = login(page).addToCart("sauce-labs-backpack");
        assertThat(inventory.cartBadge()).hasText("1");

        var cart = inventory.openCart();
        assertThat(cart.itemNames()).hasText(new String[] {"Sauce Labs Backpack"});

        var checkout = cart.checkout().enterCustomer(customer);
        assertThat(checkout.total()).containsText("$32.39");

        checkout.finish();
        assertThat(checkout.confirmationHeader()).hasText("Thank you for your order!");
    }

    private InventoryPage login(Page page) {
        return new LoginPage(page).open().loginAs(config.require("ui.user"), config.require("ui.password"));
    }
}
