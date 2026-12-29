package planner5d.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import planner5d.framework.pages.BasePage;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CatalogPanel extends BasePage {
    private static final Pattern ITEM_ID = Pattern.compile("/((?:s/)?\\d+)\\.webp");

    private final Locator interiorButton = page.locator("[data-testid='catalog-interior']");
    private final Locator subcategories = page.locator(".catalog.is-active ul.catalog-menu li");
    private final Locator freeItems =
            page.locator(".catalog.is-active .catalog-grid .catalog-item.is-draggable:not(.need-premium)");

    public CatalogPanel(Page page) {
        super(page);
    }

    @Step("Open interior catalog")
    public void openInterior() {
        interiorButton.click();
    }

    @Step("Open category '{0}'")
    public void openCategory(String title) {
        page.locator(".catalog.is-active [title='" + title + "']").click();
    }

    @Step("Open subcategory '{0}'")
    public void openSubcategory(String name) {
        subcategories.filter(new Locator.FilterOptions()
                .setHasText(Pattern.compile("^\\s*" + name))).click();
    }

    @Step("Open sofas: '{0}'")
    public void openSofas(String subcategory) {
        openInterior();
        openCategory("Living room");
        openCategory("Sofas");
        openSubcategory(subcategory);
    }

    @Step("Click catalog item #{0}")
    public String clickItem(int index) {
        Locator item = freeItems.nth(index);
        item.waitFor();
        String id = itemId(item);
        item.click();
        return id;
    }

    private String itemId(Locator item) {
        String src = item.locator("img").getAttribute("src");
        Matcher matcher = ITEM_ID.matcher(src == null ? "" : src);
        if (!matcher.find()) {
            throw new IllegalStateException("Cannot read catalog item id from image src: " + src);
        }
        return matcher.group(1);
    }
}
