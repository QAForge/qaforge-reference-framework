package tech.qaforge.tests.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tech.qaforge.framework.annotations.E2ETest;
import tech.qaforge.framework.config.TestConfig;
import tech.qaforge.pages.LoginPage;

@E2ETest
@Epic("Demo shop")
@Feature("Login")
class LoginTest {

    private final TestConfig config = TestConfig.get();

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Standard user logs in and sees the product catalogue")
    void standardUserSeesCatalogue(Page page) {
        var inventory = new LoginPage(page).open().loginAs(config.require("ui.user"), config.require("ui.password"));

        assertThat(page).hasURL(java.util.regex.Pattern.compile(".*/inventory\\.html$"));
        assertThat(inventory.title()).hasText("Products");
        assertThat(inventory.items()).not().hasCount(0);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Locked-out user gets a clear error and stays on the login page")
    void lockedOutUserIsRejected(Page page) {
        var login = new LoginPage(page)
                .open()
                .attemptLoginAs(config.require("ui.lockedUser"), config.require("ui.password"));

        assertThat(login.error()).containsText("Sorry, this user has been locked out.");
        assertThat(page).hasURL(java.util.regex.Pattern.compile(".*saucedemo\\.com/?$"));
    }
}
