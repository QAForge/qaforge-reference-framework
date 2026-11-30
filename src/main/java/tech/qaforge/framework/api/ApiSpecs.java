package tech.qaforge.framework.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import tech.qaforge.framework.config.TestConfig;

/** Shared REST Assured request specifications: base URI, JSON, timeouts, Allure logging. */
public final class ApiSpecs {

    private ApiSpecs() {}

    /** Spec for the configured API ({@code api.baseUrl}). */
    public static RequestSpecBuilder defaultSpec() {
        return forBaseUri(TestConfig.get().apiBaseUrl());
    }

    /** Spec for any base URI, e.g. a WireMock, Pact or Testcontainers endpoint. */
    public static RequestSpecBuilder forBaseUri(String baseUri) {
        return new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(restAssuredConfig())
                .addFilter(new AllureRestAssured())
                .log(LogDetail.URI);
    }

    /** Timeouts from {@code api.timeoutMs}; extend it (e.g. with an object mapper) rather than replacing it. */
    public static RestAssuredConfig restAssuredConfig() {
        int timeoutMs = TestConfig.get().number("api.timeoutMs", 15_000);
        return RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs));
    }

    public static RequestSpecification build(String baseUri) {
        return forBaseUri(baseUri).build();
    }
}
