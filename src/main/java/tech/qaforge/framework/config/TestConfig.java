package tech.qaforge.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Single source of runtime configuration.
 *
 * <p>Resolution order (first wins): JVM system property, environment variable
 * (key upper-cased, dots replaced by underscores, e.g. {@code ui.baseUrl -> UI_BASEURL}),
 * then {@code env/<env>.properties} on the classpath. Select the file with {@code -Denv=<name>}.
 * Secrets are never stored in properties files; pass them as environment variables in CI.
 */
public final class TestConfig {

    private static final TestConfig INSTANCE = new TestConfig(System.getProperty("env", "demo"));

    private final String environment;
    private final Properties fileProperties = new Properties();

    TestConfig(String environment) {
        this.environment = environment;
        String resource = "env/" + environment + ".properties";
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing configuration file on classpath: " + resource);
            }
            fileProperties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource, e);
        }
    }

    public static TestConfig get() {
        return INSTANCE;
    }

    public String environment() {
        return environment;
    }

    public Optional<String> find(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        if (isBlank(value)) {
            value = fileProperties.getProperty(key);
        }
        return isBlank(value) ? Optional.empty() : Optional.of(value.trim());
    }

    public String require(String key) {
        return find(key)
                .orElseThrow(() -> new IllegalStateException(
                        "Missing configuration key '" + key + "' for environment '" + environment + "'"));
    }

    public boolean flag(String key, boolean defaultValue) {
        return find(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    public int number(String key, int defaultValue) {
        return find(key).map(Integer::parseInt).orElse(defaultValue);
    }

    // Typed accessors for the keys every project uses

    public String uiBaseUrl() {
        return require("ui.baseUrl");
    }

    public String apiBaseUrl() {
        return require("api.baseUrl");
    }

    public String browser() {
        return find("browser").orElse("chromium");
    }

    public boolean headless() {
        return flag("headless", true);
    }

    public int uiTimeoutMs() {
        return number("ui.timeoutMs", 10_000);
    }

    public String testIdAttribute() {
        return find("ui.testIdAttribute").orElse("data-testid");
    }

    /** {@code off}, {@code on-failure} (default) or {@code always}. */
    public String traceMode() {
        return find("trace").orElse("on-failure");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
