package org.example.framework.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import io.qameta.allure.Step;
import org.example.framework.config.Config;

public abstract class BasePage {
    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    @Step("Refresh page")
    public void reload() {
        page.reload();
    }

    @Step("Wait for page to load")
    public void waitPageLoad() {
        page.waitForLoadState(LoadState.LOAD);
    }

    @Step("Open {0}")
    public void open(String path) {
        page.navigate(Config.uiBaseUrl() + path);
    }

    public String title() {
        return page.title();
    }

    public String url() {
        return page.url();
    }

    protected Locator byRumTarget(String name) {
        return page.locator("[data-rum-target='" + name + "']");
    }
}
