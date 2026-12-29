package planner5d.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import planner5d.api.UserApi;
import planner5d.support.SharedAccount;

import java.util.Map;

@Epic("API")
@Feature("Authorization")
public class UserApiTest {

    @Test(description = "GET /api/user with session cookies returns an authorized user")
    public void userIsAuthorized() {
        Assert.assertTrue(new UserApi(SharedAccount.get().cookieMap()).readUser().isAuthorized(),
                "/api/user reports an anonymous session");
    }

    @Test(description = "GET /api/user without cookies returns an anonymous session")
    public void anonymousUser() {
        Assert.assertFalse(new UserApi(Map.of()).readUser().isAuthorized(),
                "/api/user reports an authorized session without cookies");
    }
}
