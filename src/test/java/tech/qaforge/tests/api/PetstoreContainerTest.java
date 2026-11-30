package tech.qaforge.tests.api;

import static org.assertj.core.api.Assertions.assertThat;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tech.qaforge.clients.Petstore;
import tech.qaforge.framework.annotations.ApiTest;
import tech.qaforge.generated.petstore.api.PetApi;
import tech.qaforge.generated.petstore.model.Pet;
import tech.qaforge.testdata.Pets;

/**
 * Same API tests against a private, throw-away Petstore started with Testcontainers.
 * Shows the hermetic setup we use for clients: no shared state, no dependency on a public demo.
 * Skipped automatically when Docker is not available.
 */
@ApiTest
@Tag("container")
@Testcontainers(disabledWithoutDocker = true)
@Epic("Petstore API")
@Feature("Hermetic environment (Testcontainers)")
class PetstoreContainerTest {

    @Container
    static final GenericContainer<?> PETSTORE = new GenericContainer<>(
                    DockerImageName.parse("swaggerapi/petstore3:1.0.29"))
            .withExposedPorts(8080)
            .waitingFor(Wait.forHttp("/api/v3/openapi.json").forStatusCode(200));

    @Test
    @DisplayName("Pet created in an isolated Petstore can be read back")
    void createAndReadInIsolatedEnvironment() {
        PetApi pets = Petstore.pets("http://" + PETSTORE.getHost() + ":" + PETSTORE.getMappedPort(8080) + "/api/v3");
        Pet newPet = Pets.available();

        pets.addPet().body(newPet).execute(r -> r.then().statusCode(200));
        Pet fetched = pets.getPetById()
                .petIdPath(newPet.getId())
                .executeAs(r -> r.then().statusCode(200).extract().response());

        assertThat(fetched).usingRecursiveComparison().isEqualTo(newPet);
    }
}
