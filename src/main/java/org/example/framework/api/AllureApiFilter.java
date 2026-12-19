package org.example.framework.api;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.regex.Pattern;

public class AllureApiFilter implements Filter {
    private static final Pattern SECRETS =
            Pattern.compile("(\"(?:authToken|accessToken|support_hash)\"\\s*:\\s*)\"[^\"]*\"");

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        Allure.addAttachment("Request", "text/plain", request.getMethod() + " " + request.getURI());
        Response response = context.next(request, responseSpec);
        Allure.addAttachment("Response", "text/plain",
                response.statusLine() + "\n\n" + SECRETS.matcher(response.asPrettyString()).replaceAll("$1\"***\""));
        return response;
    }
}
