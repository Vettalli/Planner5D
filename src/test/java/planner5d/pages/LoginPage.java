package planner5d.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import io.qameta.allure.Step;
import planner5d.framework.config.Config;
import planner5d.framework.pages.BasePage;

public class LoginPage extends BasePage {
    private final Locator signInButton = byRumTarget("header-sign-in");
    private final Locator continueWithEmailButton = byRumTarget("auth-method-email");
    private final Locator emailInput = byRumTarget("auth-email-input");
    private final Locator codeInput = byRumTarget("auth-code-input");
    private final Locator submitEmailButton = byRumTarget("auth-email-submit");
    private final Locator submitCodeButton = byRumTarget("auth-code-submit");
    private final Locator sendCodeAgainButton = byRumTarget("auth-code-resend");

    public LoginPage(Page page) {
        super(page);
    }

    @Step("Open main page")
    public void openMainPage() {
        open("/");
    }

    @Step("Click 'Sign In'")
    public void clickSignIn() {
        signInButton.click();
    }

    @Step("Click 'Continue with email'")
    public void clickContinueWithEmail() {
        continueWithEmailButton.click();
    }

    @Step("Enter email {0}")
    public void enterEmail(String email) {
        emailInput.fill(email);
    }

    @Step("Enter code {0}")
    public void enterCode(String code) {
        codeInput.fill(code);
    }

    @Step("Submit email")
    public void submitEmail() {
        submitEmailButton.click();
    }

    @Step("Submit code")
    public void submitCode() {
        submitCodeButton.click();
    }

    @Step("Wait until 'Send code again' is enabled (resend cooldown)")
    public void waitForSendCodeAgainEnabled() {
        sendCodeAgainButton.waitFor();
        page.waitForCondition(sendCodeAgainButton::isEnabled,
                new Page.WaitForConditionOptions().setTimeout(Config.resendCodeCooldown().toMillis()));
    }

    @Step("Click 'Send code again'")
    public void clickSendCodeAgain() {
        waitForSendCodeAgainEnabled();
        sendCodeAgainButton.click();
    }

    @Step("Request sign-in code for {0}")
    public void requestCode(String email) {
        clickSignIn();
        clickContinueWithEmail();
        enterEmail(email);
        submitEmail();
        codeInput.waitFor();
    }

    @Step("Confirm sign-in with code {0}")
    public void confirmCode(String code) {
        enterCode(code);
        submitCode();
    }

    @Step("Wait until sign-in is finished, closing the PRO trial offer if it is shown")
    public void waitForSignedIn() {
        Page.WaitForConditionOptions timeout = new Page.WaitForConditionOptions().setTimeout(Config.timeoutMs());
        page.waitForCondition(() -> !isOnAuthPage() || Popups.isModalShown(page), timeout);
        if (isOnAuthPage()) {
            Popups.closeModal(page);
            page.waitForCondition(() -> !isOnAuthPage(), timeout);
        }
    }

    private boolean isOnAuthPage() {
        return page.url().contains("/auth");
    }
}
