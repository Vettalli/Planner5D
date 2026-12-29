package planner5d.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import planner5d.api.model.User;
import planner5d.framework.api.ApiClient;

import java.util.Map;

public class UserApi extends ApiClient {

    public UserApi(Map<String, String> cookies) {
        super(cookies);
    }

    @Step("GET /api/user")
    public Response getUser() {
        return request().get("/api/user");
    }

    public User readUser() {
        return getUser().then().statusCode(200).extract().as(User.class);
    }
}
