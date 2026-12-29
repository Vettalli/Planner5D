package planner5d.tests.ui;

import planner5d.support.EditorTestBase;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import planner5d.pages.CatalogPanel;
import planner5d.pages.EditorPage;

@Epic("UI")
@Feature("Editor: sofa")
public class SofaEditorTest extends EditorTestBase {

    @Test(description = "Clicking a sofa in the editor catalog adds it to the project")
    public void clickingSofaAddsItToProject() {
        EditorPage editor = openNewProject();
        CatalogPanel catalog = onPage(CatalogPanel.class);
        catalog.openSofas("Straight");

        String sofaId = catalog.clickItem(0);

        Assert.assertTrue(editor.selectedObjectWidth() > 0, "Added sofa is not selected in the editor");
        Assert.assertTrue(editor.hasFurniture(sofaId), "Project does not contain sofa " + sofaId);
    }

    @Test(description = "Added sofa is visible in editor 3D mode")
    public void addedSofaIsVisibleIn3D() {
        EditorPage editor = openNewProject();
        CatalogPanel catalog = onPage(CatalogPanel.class);
        catalog.openSofas("Straight");
        String sofaId = catalog.clickItem(0);

        editor.switchTo3D();

        Assert.assertTrue(editor.isItemVisibleIn3D(sofaId), "Sofa " + sofaId + " is not visible in 3D mode");
    }
}
