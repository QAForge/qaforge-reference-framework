package tech.qaforge.framework.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.options.ScreenshotType;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import tech.qaforge.framework.config.TestConfig;

/**
 * JUnit 5 extension that owns the Playwright lifecycle.
 *
 * <ul>
 *   <li>one {@link Playwright} + {@link Browser} per test class (classes may run in parallel),
 *   <li>a fresh {@link BrowserContext} + {@link Page} per test (full isolation: cookies, storage),
 *   <li>on failure: full-page screenshot and Playwright trace attached to the Allure report.
 * </ul>
 *
 * <p>Inject {@code Page} (or {@code BrowserContext}) as a test method parameter.
 */
public class PlaywrightExtension implements BeforeEachCallback, AfterEachCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NS = ExtensionContext.Namespace.create(PlaywrightExtension.class);
    private static final Path TRACE_DIR = Paths.get("target", "playwright-traces");

    private final TestConfig config = TestConfig.get();

    @Override
    public void beforeEach(ExtensionContext context) {
        Browser browser = classLevelBrowser(context);
        BrowserContext browserContext = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL(config.uiBaseUrl())
                .setViewportSize(1440, 900)
                .setLocale("en-US"));
        browserContext.setDefaultTimeout(config.uiTimeoutMs());
        if (!"off".equals(config.traceMode())) {
            browserContext
                    .tracing()
                    .start(new Tracing.StartOptions()
                            .setScreenshots(true)
                            .setSnapshots(true)
                            .setSources(false));
        }
        Page page = browserContext.newPage();
        ExtensionContext.Store store = context.getStore(NS);
        store.put(BrowserContext.class, browserContext);
        store.put(Page.class, page);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        ExtensionContext.Store store = context.getStore(NS);
        BrowserContext browserContext = store.remove(BrowserContext.class, BrowserContext.class);
        Page page = store.remove(Page.class, Page.class);
        if (browserContext == null) {
            return;
        }
        boolean failed = context.getExecutionException().isPresent();
        try {
            if (failed && page != null && !page.isClosed()) {
                byte[] png = page.screenshot(
                        new Page.ScreenshotOptions().setFullPage(true).setType(ScreenshotType.PNG));
                Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
            }
            stopTracing(context, browserContext, failed);
        } finally {
            browserContext.close();
        }
    }

    private void stopTracing(ExtensionContext context, BrowserContext browserContext, boolean failed) {
        String mode = config.traceMode();
        if ("off".equals(mode)) {
            return;
        }
        if (!failed && !"always".equals(mode)) {
            browserContext.tracing().stop();
            return;
        }
        Path trace = TRACE_DIR.resolve(safeName(context.getUniqueId()) + ".zip");
        browserContext.tracing().stop(new Tracing.StopOptions().setPath(trace));
        try {
            Allure.addAttachment(
                    "Playwright trace (open at trace.playwright.dev)",
                    "application/zip",
                    Files.newInputStream(trace),
                    "zip");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Browser classLevelBrowser(ExtensionContext context) {
        ExtensionContext classContext = context.getParent().orElse(context);
        return classContext
                .getStore(NS)
                .getOrComputeIfAbsent(BrowserHolder.class, key -> BrowserHolder.launch(config), BrowserHolder.class)
                .browser();
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        Class<?> type = parameterContext.getParameter().getType();
        return type == Page.class || type == BrowserContext.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        Class<?> type = parameterContext.getParameter().getType();
        return extensionContext.getStore(NS).get(type, type);
    }

    private static String safeName(String raw) {
        return raw.replaceAll("[^a-zA-Z0-9-_]+", "_");
    }

    /** Closed automatically by JUnit when the class-level store is discarded. */
    private record BrowserHolder(Playwright playwright, Browser browser) implements AutoCloseable {

        static BrowserHolder launch(TestConfig config) {
            Playwright playwright = Playwright.create();
            playwright.selectors().setTestIdAttribute(config.testIdAttribute());
            BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(config.headless());
            config.find("browser.executablePath").map(Paths::get).ifPresent(options::setExecutablePath);
            BrowserType type = switch (config.browser()) {
                case "firefox" -> playwright.firefox();
                case "webkit" -> playwright.webkit();
                default -> playwright.chromium();
            };
            return new BrowserHolder(playwright, type.launch(options));
        }

        @Override
        public void close() {
            browser.close();
            playwright.close();
        }
    }
}
