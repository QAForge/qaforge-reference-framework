package tech.qaforge.tests.api;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tech.qaforge.clients.Petstore;
import tech.qaforge.framework.annotations.ApiTest;
import tech.qaforge.framework.data.TestData;
import tech.qaforge.generated.petstore.api.PetApi;
import tech.qaforge.generated.petstore.model.Pet;
import tech.qaforge.testdata.Pets;

@ApiTest
@Epic("Petstore API")
@Feature("Pet lifecycle")
class PetLifecycleTest {

    private final PetApi pets = Petstore.pets();

    @BeforeEach
    void reportSeed() {
        TestData.reportSeed();
    }

    @Test
    @DisplayName("Created pet can be read back with identical business data and a valid schema")
    void createdPetCanBeReadBack() {
        Pet newPet = Pets.available();

        Pet created = create(newPet);
        assertThat(created).usingRecursiveComparison().isEqualTo(newPet);

        Pet fetched = pets.getPetById()
                .petIdPath(newPet.getId())
                .execute(r -> r.then()
                        .statusCode(200)
                        .body(matchesJsonSchemaInClasspath("schemas/pet.schema.json"))
                        .extract()
                        .as(Pet.class));
        assertThat(fetched).usingRecursiveComparison().isEqualTo(newPet);
    }

    @Test
    @DisplayName("Selling a pet changes its status and keeps all other data")
    void sellingPetChangesOnlyStatus() {
        Pet pet = create(Pets.available());

        Pet sold = pets.updatePet()
                .body(pet.status(Pet.StatusEnum.SOLD))
                .executeAs(r -> r.then().statusCode(200).extract().response());

        assertThat(sold.getStatus()).isEqualTo(Pet.StatusEnum.SOLD);
        assertThat(sold).usingRecursiveComparison().ignoringFields("status").isEqualTo(pet);
    }

    @Test
    @Description("Negative path: a deleted pet must not be returned any more")
    @DisplayName("Deleted pet is no longer found")
    void deletedPetIsNotFound() {
        Pet pet = create(Pets.available());

        pets.deletePet().petIdPath(pet.getId()).execute(r -> r.then().statusCode(200));

        pets.getPetById().petIdPath(pet.getId()).execute(r -> r.then().statusCode(404));
    }

    @Step("Create pet {pet.name}")
    private Pet create(Pet pet) {
        return pets.addPet()
                .body(pet)
                .executeAs(r -> r.then().statusCode(200).extract().response());
    }
}
