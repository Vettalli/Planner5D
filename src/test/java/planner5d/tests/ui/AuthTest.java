package planner5d.tests.ui;

import planner5d.support.BaseTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIResponse;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import planner5d.framework.config.Config;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;

@Epic("UI")
@Feature("Authorization")
public class AuthTest extends BaseTest {

    @Test(groups = "critical", description = "Session is authorized after sign-in via mail.tm")
    public void userIsAuthorized() throws IOException {
        APIResponse response = getPage().request().get(Config.uiBaseUrl() + "/api/user");

        int auth = new ObjectMapper().readTree(response.text()).path("auth").asInt(0);
        Assert.assertNotEquals(auth, 0, "/api/user reports an anonymous session: " + response.text());
    }

    @Test(description = "Editor opens without redirect to the sign-in page")
    public void editorOpensWithoutRedirectToSignIn() {
        getPage().navigate(Config.uiBaseUrl() + "/editor");
        getPage().waitForLoadState();

        Assert.assertFalse(getPage().url().contains("/auth"),
                "Redirected to sign-in page: " + getPage().url());
    }
}
