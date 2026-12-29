package planner5d.tests.api;

import planner5d.support.AuthSession;
import com.microsoft.playwright.options.Cookie;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import planner5d.framework.api.AllureApiFilter;
import planner5d.framework.config.Config;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("API")
@Feature("Authorization")
public class UserApiTest {

    @Test(description = "GET /api/user with session cookies returns an authorized user")
    public void userIsAuthorized() {
        RequestSpecification request = RestAssured.given()
                .baseUri(Config.uiBaseUrl())
                .filter(new AllureApiFilter());
        for (Cookie cookie : AuthSession.cookies()) {
            request.cookie(cookie.name, cookie.value);
        }

        Response response = request.get("/api/user");

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotEquals(response.jsonPath().getInt("auth"), 0, "Anonymous session: " + response.asString());
    }

    @Test(description = "GET /api/user without cookies returns an anonymous session")
    public void anonymousUser() {
        Response response = RestAssured.given()
                .baseUri(Config.uiBaseUrl())
                .filter(new AllureApiFilter())
                .get("/api/user");

        Assert.assertEquals(response.jsonPath().getInt("auth"), 0);
    }
}
