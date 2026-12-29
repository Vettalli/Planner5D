package planner5d.tests.ui;

import planner5d.support.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import planner5d.pages.HomePage;

@Epic("UI")
@Feature("Home page")
public class HomePageTest extends BaseTest {
    @Test(groups = "critical", description = "Home page opens and has a title")
    public void homePageOpens() {
        HomePage home = onPage(HomePage.class);
        home.waitPageLoad();

        Assert.assertFalse(home.title().isBlank(), "Page title is empty");
    }
}
