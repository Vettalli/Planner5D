package planner5d.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import planner5d.framework.pages.BasePage;

public class ProjectsPage extends BasePage {
    private final Locator floorPlans = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Floor Plans").setExact(true));
    private final Locator fromScratchButton = page.locator("button.get-started-panel-button.scratch");

    public ProjectsPage(Page page) {
        super(page);
    }

    @Step("Open spaces")
    public void openSpaces() {
        open("/spaces");
        new OnboardingPage(page).closePaywallIfShown();
    }

    @Step("Click 'Floor Plans'")
    public void openFloorPlans() {
        floorPlans.click();
    }

    @Step("Click 'From Scratch'")
    public void clickFromScratch() {
        fromScratchButton.click();
    }
}
