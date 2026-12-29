package planner5d.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.qameta.allure.Step;
import planner5d.framework.config.Config;
import planner5d.framework.pages.BasePage;

public class OnboardingPage extends BasePage {
    private final Locator roleQuestion = page.getByText("Which best describes you?");
    private final Locator goalQuestion = page.getByText("What are you looking to do with Planner 5D?");
    private final Locator surveyStep = byRumTarget("auth-survey-step");
    private final Locator continueButton = byRumTarget("auth-survey-continue");
    private final Locator paywallCard = page.locator("div.modal-card:visible").first();
    private final Locator paywallCloseButton = page.locator("div.modal-card:visible .js-modal-close:visible").first();

    public OnboardingPage(Page page) {
        super(page);
    }

    @Step("Answer 'Which best describes you?' with '{0}'")
    public void answerRoleQuestion(String option) {
        roleQuestion.waitFor();
        selectOption(option);
        continueButton.click();
    }

    @Step("Answer 'What are you looking to do with Planner 5D?' with '{0}'")
    public void answerGoalQuestion(String option) {
        goalQuestion.waitFor();
        selectOption(option);
        continueButton.click();
    }

    @Step("Close PRO trial paywall if shown")
    public void closePaywallIfShown() {
        try {
            paywallCard.waitFor(new Locator.WaitForOptions().setTimeout(Config.paywallTimeout().toMillis()));
        } catch (PlaywrightException e) {
            return;
        }
        try {
            paywallCloseButton.click(new Locator.ClickOptions().setTimeout(5000));
        } catch (PlaywrightException e) {
            page.keyboard().press("Escape");
        }
        paywallCard.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    private void selectOption(String option) {
        surveyStep.getByText(option, new Locator.GetByTextOptions().setExact(true)).click();
    }
}
