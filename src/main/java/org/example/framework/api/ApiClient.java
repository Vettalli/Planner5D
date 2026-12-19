package org.example.framework.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.example.framework.config.Config;

public class ApiClient {
    protected RequestSpecification spec() {
        return RestAssured.given(baseSpec());
    }

    private static RequestSpecification baseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.apiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(RestAssuredConfig.config().objectMapperConfig(new ObjectMapperConfig()))
                .addFilter(new AllureApiFilter())
                .log(io.restassured.filter.log.LogDetail.URI)
                .build();
    }
}
