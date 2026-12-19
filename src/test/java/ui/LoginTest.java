package ui;

import base.AuthSession;
import base.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.example.framework.config.Config;
import org.example.framework.mail.MailTmClient;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.LoginPage;
import pageobjects.OnboardingPage;

import java.time.Instant;

@Epic("UI")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Override
    protected boolean signedIn() {
        return false;
    }

    @Test(description = "Sign in with email and 6-digit code")
    public void signInWithEmailCode() {
        MailTmClient mailbox = MailTmClient.createMailbox();
        LoginPage loginPage = onPage(LoginPage.class);
        loginPage.openMainPage();

        Instant requestedAt = Instant.now();
        loginPage.requestCode(mailbox.address());
        String code = mailbox.waitForCode(requestedAt, Config.mailCodeTimeout());
        loginPage.confirmCode(code);

        OnboardingPage onboarding = onPage(OnboardingPage.class);
        onboarding.answerGoalQuestion("Something else (not listed here)");
        onboarding.answerRoleQuestion("Other");
        onboarding.closePaywallIfShown();
        loginPage.waitForSignedIn();

        Assert.assertTrue(AuthSession.isAuthorized(getPage().context()), "Session is anonymous after sign-in");
    }

    @Test(description = "Sign in with the code received after 'Send code again'")
    public void signInWithResentCode() {
        MailTmClient mailbox = MailTmClient.createMailbox();
        LoginPage loginPage = onPage(LoginPage.class);
        loginPage.openMainPage();

        Instant requestedAt = Instant.now();
        loginPage.requestCode(mailbox.address());
        String firstCode = mailbox.waitForCode(requestedAt, Config.mailCodeTimeout());

        Instant resentAt = Instant.now();
        loginPage.clickSendCodeAgain();
        String secondCode = mailbox.waitForCode(resentAt, Config.mailCodeTimeout(), firstCode);
        Assert.assertNotEquals(secondCode, firstCode, "Resent code must differ from the first one");

        loginPage.confirmCode(secondCode);

        OnboardingPage onboarding = onPage(OnboardingPage.class);
        onboarding.answerGoalQuestion("Something else (not listed here)");
        onboarding.answerRoleQuestion("Other");
        onboarding.closePaywallIfShown();
        loginPage.waitForSignedIn();

        Assert.assertTrue(AuthSession.isAuthorized(getPage().context()), "Session is anonymous after sign-in");
    }
}
