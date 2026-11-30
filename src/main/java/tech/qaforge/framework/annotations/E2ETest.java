package tech.qaforge.framework.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import tech.qaforge.framework.ui.PlaywrightExtension;

/** Browser test: gets an isolated Playwright {@code Page} per test, trace and screenshot on failure. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Tag("e2e")
@ExtendWith(PlaywrightExtension.class)
public @interface E2ETest {}
