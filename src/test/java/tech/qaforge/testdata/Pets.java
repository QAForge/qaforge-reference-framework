package tech.qaforge.testdata;

import java.util.List;
import tech.qaforge.framework.data.TestData;
import tech.qaforge.generated.petstore.model.Category;
import tech.qaforge.generated.petstore.model.Pet;
import tech.qaforge.generated.petstore.model.Tag;

/** Builders for valid, synthetic Pet payloads. Tests change only the field they are about. */
public final class Pets {

    private Pets() {}

    public static Pet available() {
        var faker = TestData.faker();
        return new Pet()
                .id(TestData.uniqueId())
                .name(faker.dog().name())
                .category(new Category().id(1L).name("Dogs"))
                .photoUrls(List.of(
                        "https://example.test/photos/" + faker.internet().uuid() + ".jpg"))
                .tags(List.of(new Tag().id(1L).name("qaforge")))
                .status(Pet.StatusEnum.AVAILABLE);
    }
}
