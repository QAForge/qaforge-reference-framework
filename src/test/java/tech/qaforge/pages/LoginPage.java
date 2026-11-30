package tech.qaforge.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import tech.qaforge.framework.ui.BasePage;

public class LoginPage extends BasePage {

    public LoginPage(Page page) {
        super(page);
    }

    @Step("Open login page")
    public LoginPage open() {
        page.navigate("/");
        return this;
    }

    @Step("Log in as {user}")
    public InventoryPage loginAs(String user, String password) {
        submit(user, password);
        return new InventoryPage(page);
    }

    @Step("Try to log in as {user}")
    public LoginPage attemptLoginAs(String user, String password) {
        submit(user, password);
        return this;
    }

    public Locator error() {
        return byTestId("error");
    }

    private void submit(String user, String password) {
        byTestId("username").fill(user);
        byTestId("password").fill(password);
        byTestId("login-button").click();
    }
}
