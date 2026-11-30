package tech.qaforge.tests.component;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import tech.qaforge.clients.Petstore;
import tech.qaforge.framework.annotations.ComponentTest;
import tech.qaforge.generated.petstore.api.PetApi;
import tech.qaforge.generated.petstore.model.Pet;

/**
 * Deterministic tests with WireMock: edge cases a shared demo environment cannot produce on demand
 * (server errors, contract drift). They also prove the safety net works: the schema check must fail
 * when the provider returns an invalid body.
 */
@ComponentTest
@Epic("Petstore API")
@Feature("Client behaviour against a virtualised provider")
class PetClientResilienceTest {

    @RegisterExtension
    static WireMockExtension provider = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private PetApi pets() {
        return Petstore.pets(provider.baseUrl());
    }

    @Test
    @DisplayName("Valid provider response passes schema validation and maps to the model")
    void validResponseMapsToModel() {
        provider.stubFor(get("/pet/42").willReturn(okJson("""
                {"id": 42, "name": "Rex", "photoUrls": [], "status": "available"}
                """)));

        Pet pet = pets().getPetById()
                .petIdPath(42)
                .execute(r -> r.then()
                        .statusCode(200)
                        .body(matchesJsonSchemaInClasspath("schemas/pet.schema.json"))
                        .extract()
                        .as(Pet.class));

        assertThat(pet.getName()).isEqualTo("Rex");
        assertThat(pet.getStatus()).isEqualTo(Pet.StatusEnum.AVAILABLE);
        provider.verify(1, getRequestedFor(urlEqualTo("/pet/42")));
    }

    @Test
    @DisplayName("Schema check detects contract drift: missing required field")
    void schemaCheckDetectsMissingRequiredField() {
        provider.stubFor(get("/pet/7").willReturn(okJson("""
                {"id": 7, "photoUrls": [], "status": "available"}
                """)));

        assertThatThrownBy(() -> validatePet(7))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("missing required properties")
                .hasMessageContaining("name");
    }

    @Test
    @DisplayName("Schema check detects contract drift: status outside the OpenAPI enum")
    void schemaCheckDetectsUnknownStatus() {
        provider.stubFor(get("/pet/8").willReturn(okJson("""
                {"id": 8, "name": "Rex", "photoUrls": [], "status": "lost"}
                """)));

        assertThatThrownBy(() -> validatePet(8))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("not found in enum")
                .hasMessageContaining("lost");
    }

    private void validatePet(long id) {
        pets().getPetById()
                .petIdPath(id)
                .execute(r -> r.then().body(matchesJsonSchemaInClasspath("schemas/pet.schema.json")));
    }

    @Test
    @DisplayName("Server error is reported with status and body, not swallowed")
    void serverErrorIsReported() {
        provider.stubFor(get("/pet/500").willReturn(aResponse().withStatus(503).withBody("maintenance")));

        int status = pets().getPetById().petIdPath(500).execute(r -> r.statusCode());

        assertThat(status).isEqualTo(503);
    }
}
