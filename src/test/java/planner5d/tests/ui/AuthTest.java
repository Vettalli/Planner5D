package planner5d.tests.ui;

import planner5d.support.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import planner5d.framework.config.Config;
import planner5d.support.AuthSession;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("UI")
@Feature("Authorization")
public class AuthTest extends BaseTest {

    @Test(groups = "critical", description = "Session is authorized after sign-in via mail.tm")
    public void userIsAuthorized() {
        Assert.assertTrue(AuthSession.isAuthorized(getPage().context()), "/api/user reports an anonymous session");
    }

    @Test(description = "Editor opens without redirect to the sign-in page")
    public void editorOpensWithoutRedirectToSignIn() {
        getPage().navigate(Config.uiBaseUrl() + "/editor");
        getPage().waitForLoadState();

        Assert.assertFalse(getPage().url().contains("/auth"),
                "Redirected to sign-in page: " + getPage().url());
    }
}
