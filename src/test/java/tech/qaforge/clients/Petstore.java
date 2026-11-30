package tech.qaforge.clients;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static tech.qaforge.generated.petstore.JacksonObjectMapper.jackson;

import tech.qaforge.framework.api.ApiSpecs;
import tech.qaforge.framework.config.TestConfig;
import tech.qaforge.generated.petstore.ApiClient;
import tech.qaforge.generated.petstore.api.PetApi;

/**
 * Entry point to the Petstore API client generated from {@code openapi/petstore.yaml}.
 *
 * <p>The generated code is rebuilt on every compile, so a change in the spec immediately breaks
 * compilation of affected tests instead of failing silently at runtime.
 */
public final class Petstore {

    private Petstore() {}

    /** Client for the configured environment ({@code api.baseUrl}). */
    public static PetApi pets() {
        return pets(TestConfig.get().apiBaseUrl());
    }

    /** Client for any base URI: WireMock, the Pact mock server or a Testcontainers instance. */
    public static PetApi pets(String baseUri) {
        return ApiClient.api(ApiClient.Config.apiConfig()
                        .reqSpecSupplier(() -> ApiSpecs.forBaseUri(baseUri)
                                .setConfig(ApiSpecs.restAssuredConfig()
                                        .objectMapperConfig(objectMapperConfig().defaultObjectMapper(jackson())))))
                .pet();
    }
}
