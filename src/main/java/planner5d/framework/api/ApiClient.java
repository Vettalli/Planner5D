package planner5d.framework.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import planner5d.framework.config.Config;

import java.util.Map;

public abstract class ApiClient {
    private final Map<String, String> cookies;

    protected ApiClient(Map<String, String> cookies) {
        this.cookies = Map.copyOf(cookies);
    }

    protected RequestSpecification request() {
        return RestAssured.given(new RequestSpecBuilder()
                .setBaseUri(Config.apiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addCookies(cookies)
                .addFilter(new AllureApiFilter())
                .log(LogDetail.URI)
                .build());
    }
}
