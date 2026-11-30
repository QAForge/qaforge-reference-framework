package tech.qaforge.tests.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.microsoft.playwright.Page;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTag;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Tag;

/**
 * Executable team conventions. These rules also bind AI agents: generated code that violates them
 * fails the build before a human even reviews it.
 */
@ArchTag("architecture")
@AnalyzeClasses(packages = "tech.qaforge", importOptions = ImportOption.DoNotIncludeJars.class)
class ConventionsTest {

    private static final String GENERATED = "tech.qaforge.generated..";

    @ArchTest
    static final ArchRule no_thread_sleep = noClasses()
            .should()
            .callMethod(Thread.class, "sleep", long.class)
            .orShould()
            .callMethod(Thread.class, "sleep", long.class, int.class)
            .orShould()
            .callMethod(Page.class, "waitForTimeout", double.class)
            .because("fixed waits make tests slow and flaky; wait for a state (web-first assertions, waitFor)");

    @ArchTest
    static final ArchRule page_objects_do_not_assert = noClasses()
            .that()
            .resideInAPackage("tech.qaforge.pages..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.assertj..", "org.junit..", "com.microsoft.playwright.assertions..")
            .because("Page Objects model user actions; verification belongs in tests");

    @ArchTest
    static final ArchRule tests_are_categorised = classes()
            .that()
            .resideInAPackage("tech.qaforge.tests..")
            .and()
            .haveSimpleNameEndingWith("Test")
            .and()
            .areTopLevelClasses()
            .and()
            .areNotAnnotatedWith(ArchTag.class)
            .should()
            .beMetaAnnotatedWith(Tag.class)
            .orShould()
            .beAnnotatedWith(Tag.class)
            .because("every test must be selectable in CI by tag (e2e, api, contract, component, architecture)");

    @ArchTest
    static final ArchRule no_console_output = noClasses()
            .that()
            .resideOutsideOfPackage(GENERATED)
            .should()
            .accessField(System.class, "out")
            .orShould()
            .accessField(System.class, "err")
            .because("use Allure steps/attachments or a logger so output lands in the report");

    @ArchTest
    static final ArchRule no_selenium = noClasses()
            .should()
            .dependOnClassesThat()
            .resideInAPackage("org.openqa.selenium..")
            .because("Playwright is the default E2E engine; Selenium only in client projects that already use it");
}
