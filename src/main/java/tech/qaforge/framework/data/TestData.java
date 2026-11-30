package tech.qaforge.framework.data;

import io.qameta.allure.Allure;
import java.util.Locale;
import java.util.Random;
import net.datafaker.Faker;

/**
 * Synthetic test data only. Production or personal data never enters tests or AI prompts.
 *
 * <p>Every run uses a seed (random, or fixed with {@code -Ddata.seed=123}). The seed is attached
 * to the Allure report; re-run with {@code -Ddata.seed=<seed> -Djunit.parallel=false} to reproduce the data.
 */
public final class TestData {

    private static final long SEED = Long.getLong("data.seed", new Random().nextLong());
    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(() ->
            new Faker(Locale.ENGLISH, new Random(SEED ^ Thread.currentThread().threadId())));

    private TestData() {}

    public static Faker faker() {
        return FAKER.get();
    }

    public static long seed() {
        return SEED;
    }

    /** Records the seed as an Allure parameter of the current test. */
    public static void reportSeed() {
        Allure.parameter("data.seed", SEED);
    }

    /** Large random id, unlikely to collide on shared public demo environments. */
    public static long uniqueId() {
        return faker().number().numberBetween(1_000_000_000L, 9_000_000_000L);
    }
}
