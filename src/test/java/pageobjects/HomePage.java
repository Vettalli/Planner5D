package pageobjects;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import org.example.framework.pages.BasePage;

public class HomePage extends BasePage {
    public HomePage(Page page) {
        super(page);
    }

    @Step("Get heading text")
    public String headingText() {
        return page.locator("h1").first().innerText();
    }
}
