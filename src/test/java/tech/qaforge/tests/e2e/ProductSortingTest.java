package tech.qaforge.tests.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Page;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.Comparator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tech.qaforge.framework.annotations.E2ETest;
import tech.qaforge.framework.config.TestConfig;
import tech.qaforge.pages.InventoryPage;
import tech.qaforge.pages.InventoryPage.SortOrder;
import tech.qaforge.pages.LoginPage;

@E2ETest
@Epic("Demo shop")
@Feature("Catalogue")
class ProductSortingTest {

    private final TestConfig config = TestConfig.get();

    @ParameterizedTest(name = "sort {0}")
    @EnumSource(
            value = SortOrder.class,
            names = {"PRICE_ASC", "PRICE_DESC"})
    @DisplayName("Products are sorted by price as selected")
    void productsAreSortedByPrice(SortOrder order, Page page) {
        InventoryPage inventory = new LoginPage(page)
                .open()
                .loginAs(config.require("ui.user"), config.require("ui.password"))
                .sortBy(order);

        Comparator<Double> expected =
                order == SortOrder.PRICE_ASC ? Comparator.naturalOrder() : Comparator.reverseOrder();
        assertThat(inventory.displayedPrices()).hasSizeGreaterThan(1).isSortedAccordingTo(expected);
    }
}
