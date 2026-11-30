package tech.qaforge.framework.ui;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Base for all Page Objects.
 *
 * <p>Rules (enforced by review and ArchUnit): Page Objects expose user intentions
 * ({@code login(user)}), never assertions; locate elements by test id or ARIA role; never sleep.
 * Playwright auto-waits for actionability, and web-first assertions ({@code assertThat(locator)})
 * retry until the timeout.
 */
public abstract class BasePage {

    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    protected Locator byTestId(String testId) {
        return page.getByTestId(testId);
    }

    public Page page() {
        return page;
    }
}
