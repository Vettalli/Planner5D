package planner5d.tests.ui;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import planner5d.api.UserApi;
import planner5d.framework.mail.Mailboxes;
import planner5d.support.BaseTest;
import planner5d.support.SignUpFlow;

@Epic("UI")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Override
    protected boolean signedIn() {
        return false;
    }

    @Test(description = "Sign in with email and 6-digit code")
    public void signInWithEmailCode() {
        SignUpFlow flow = new SignUpFlow(getPage(), Mailboxes.create());

        flow.signIn(flow.requestCode());

        Assert.assertTrue(new UserApi(sessionCookies()).readUser().isAuthorized(), "Session is anonymous after sign-in");
    }

    @Test(description = "Sign in with the code received after 'Send code again'")
    public void signInWithResentCode() {
        SignUpFlow flow = new SignUpFlow(getPage(), Mailboxes.create());
        String firstCode = flow.requestCode();

        String secondCode = flow.resendCode(firstCode);
        Assert.assertNotEquals(secondCode, firstCode, "Resent code must differ from the first one");
        flow.signIn(secondCode);

        Assert.assertTrue(new UserApi(sessionCookies()).readUser().isAuthorized(), "Session is anonymous after sign-in");
    }
}
