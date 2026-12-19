package pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.qameta.allure.Step;
import org.example.framework.config.Config;
import org.example.framework.pages.BasePage;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class EditorPage extends BasePage {
    private static final String ITEM_VISIBLE_IN_3D_JS = """
            id => {
              const r3d = window.Editor && Editor._project && Editor._project._render3d;
              if (!r3d || !r3d.scene || !r3d.camera) return false;
              let hit = null;
              r3d.scene.traverse(n => {
                const l = n._l2d;
                if (!hit && l && l._type === 'Ns' && String(l.config && l.config.id) === id) hit = n;
              });
              if (!hit || !hit.visible) return false;
              const box = new THREE.Box3().setFromObject(hit);
              if (box.isEmpty()) return false;
              const cam = r3d.camera;
              cam.updateMatrixWorld();
              const frustum = new THREE.Frustum().setFromProjectionMatrix(
                  new THREE.Matrix4().multiplyMatrices(cam.projectionMatrix, cam.matrixWorldInverse));
              return frustum.intersectsBox(box);
            }
            """;

    private static final String HAS_FURNITURE_JS = """
            id => Editor._project.getItemsByType('Ns').some(item => String(item.config && item.config.id) === id)
            """;

    private final Locator catalogInterior = page.locator("[data-testid='catalog-interior']");
    private final Locator widthInput = page.locator(
            ".additional-toolbar.is-active label.additional-toolbar-input:has-text('Width, cm') input");
    private final Locator button3d = page.locator("button:visible:text-is('3D')");
    private final Locator shortcutsClose = page.locator(".shortcuts-onboarding.is-active .js-modal-close");

    public EditorPage(Page page) {
        super(page);
    }

    @Step("Wait until editor is loaded")
    public void waitLoaded() {
        page.waitForURL(url -> url.contains("/editor"));
        catalogInterior.waitFor();
    }

    public String projectKey() {
        String query = URI.create(page.url()).getRawQuery();
        for (String pair : query == null ? new String[0] : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].equals("key")) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        throw new IllegalStateException("No project key in editor URL: " + page.url());
    }

    @Step("Check project in the editor contains catalog item {0}")
    public boolean hasFurniture(String itemId) {
        return becomesTrue(HAS_FURNITURE_JS, itemId);
    }

    @Step("Read width of the selected object")
    public double selectedObjectWidth() {
        widthInput.waitFor();
        return Double.parseDouble(widthInput.inputValue().trim());
    }

    @Step("Delete the selected object")
    public void deleteSelectedObject() {
        widthInput.waitFor();
        page.keyboard().press("Delete");
        widthInput.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    @Step("Switch to 3D mode")
    public void switchTo3D() {
        button3d.click();
        page.waitForCondition(() -> String.valueOf(button3d.getAttribute("class")).contains("is-active"));
        closeShortcutsIfShown();
    }

    @Step("Check catalog item {0} is visible in 3D")
    public boolean isItemVisibleIn3D(String itemId) {
        return becomesTrue(ITEM_VISIBLE_IN_3D_JS, itemId);
    }

    private boolean becomesTrue(String script, String itemId) {
        try {
            page.waitForFunction(script, itemId,
                    new Page.WaitForFunctionOptions().setTimeout(Config.timeoutMs()));
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    private void closeShortcutsIfShown() {
        try {
            shortcutsClose.click(new Locator.ClickOptions().setTimeout(5000));
        } catch (PlaywrightException ignored) {
        }
    }
}
