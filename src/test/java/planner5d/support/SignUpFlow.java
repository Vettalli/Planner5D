package planner5d.support;

import io.qameta.allure.Step;
import com.microsoft.playwright.Page;
import planner5d.framework.config.Config;
import planner5d.framework.mail.Mailbox;
import planner5d.pages.LoginPage;
import planner5d.pages.OnboardingPage;

import java.time.Instant;

public class SignUpFlow {
    private static final String GOAL = "Something else (not listed here)";
    private static final String ROLE = "Other";

    private final Mailbox mailbox;
    private final LoginPage loginPage;
    private final OnboardingPage onboarding;

    public SignUpFlow(Page page, Mailbox mailbox) {
        this.mailbox = mailbox;
        this.loginPage = new LoginPage(page);
        this.onboarding = new OnboardingPage(page);
    }

    @Step("Request a sign-in code")
    public String requestCode() {
        loginPage.openMainPage();
        Instant requestedAt = Instant.now();
        loginPage.requestCode(mailbox.address());
        return mailbox.waitForCode(requestedAt, Config.mailCodeTimeout());
    }

    @Step("Request the sign-in code again")
    public String resendCode(String previousCode) {
        Instant resentAt = Instant.now();
        loginPage.clickSendCodeAgain();
        return mailbox.waitForCode(resentAt, Config.mailCodeTimeout(), previousCode);
    }

    @Step("Sign in with the code and finish onboarding")
    public void signIn(String code) {
        loginPage.confirmCode(code);
        onboarding.answerGoalQuestion(GOAL);
        onboarding.answerRoleQuestion(ROLE);
        loginPage.waitForSignedIn();
    }
}
