package planner5d.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import planner5d.framework.pages.BasePage;

public class OnboardingPage extends BasePage {
    private final Locator roleQuestion = page.getByText("Which best describes you?");
    private final Locator goalQuestion = page.getByText("What are you looking to do with Planner 5D?");
    private final Locator surveyStep = byRumTarget("auth-survey-step");
    private final Locator continueButton = byRumTarget("auth-survey-continue");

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

    private void selectOption(String option) {
        surveyStep.getByText(option, new Locator.GetByTextOptions().setExact(true)).click();
    }
}
