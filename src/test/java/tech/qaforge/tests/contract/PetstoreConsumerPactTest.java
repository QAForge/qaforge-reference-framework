package tech.qaforge.tests.contract;

import static org.assertj.core.api.Assertions.assertThat;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import tech.qaforge.clients.Petstore;
import tech.qaforge.framework.annotations.ContractTest;
import tech.qaforge.generated.petstore.model.Pet;

/**
 * Consumer side of a consumer-driven contract. The generated pact file
 * ({@code target/pacts/*.json}) is published to a Pact Broker and verified by the provider's build.
 * Matchers describe types and formats, not concrete values, so the contract stays stable.
 */
@ContractTest
@Epic("Petstore API")
@Feature("Consumer contract")
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "petstore-api")
class PetstoreConsumerPactTest {

    @Pact(consumer = "qaforge-demo-shop")
    V4Pact existingPet(PactDslWithProvider builder) {
        return builder.given("pet 10 exists")
                .uponReceiving("a request for pet 10")
                .path("/pet/10")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .integerType("id", 10L)
                        .stringType("name", "doggie")
                        .stringMatcher("status", "available|pending|sold", "available")
                        .array("photoUrls")
                        .closeArray())
                .toPact(V4Pact.class);
    }

    @Test
    @DisplayName("Client reads a pet according to the agreed contract")
    void clientReadsPet(MockServer mockServer) {
        Pet pet = Petstore.pets(mockServer.getUrl())
                .getPetById()
                .petIdPath(10)
                .executeAs(r -> r.then().statusCode(200).extract().response());

        assertThat(pet.getId()).isEqualTo(10L);
        assertThat(pet.getName()).isNotBlank();
        assertThat(pet.getStatus()).isNotNull();
    }
}
