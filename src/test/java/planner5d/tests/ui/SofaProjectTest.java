package planner5d.tests.ui;

import planner5d.support.EditorTestBase;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import planner5d.pages.CatalogPanel;
import planner5d.pages.EditorPage;

import java.util.ArrayList;
import java.util.List;

@Epic("UI")
@Feature("Editor: sofa in the saved project")
public class SofaProjectTest extends EditorTestBase {
    private static final int SOFA_COUNT = 3;

    @Test(description = "Deleted sofa is removed from the project")
    public void deletedSofaIsRemovedFromProject() {
        EditorPage editor = openNewProject();
        CatalogPanel catalog = onPage(CatalogPanel.class);
        catalog.openSofas("Straight");
        String sofaId = catalog.clickItem(0);
        Assert.assertTrue(savedFurnitureIds(editor.projectKey()).contains(sofaId),
                "Sofa " + sofaId + " was not saved before deletion");

        editor.deleteSelectedObject();

        List<String> furnitureIds = savedFurnitureIds(editor.projectKey());
        Assert.assertFalse(furnitureIds.contains(sofaId),
                "Deleted sofa " + sofaId + " is still in the project: " + furnitureIds);
    }

    @Test(description = "Several different sofas are added to the project")
    public void severalSofasAreAddedToProject() {
        EditorPage editor = openNewProject();
        CatalogPanel catalog = onPage(CatalogPanel.class);
        catalog.openSofas("Straight");

        List<String> sofaIds = new ArrayList<>();
        for (int i = 0; i < SOFA_COUNT; i++) {
            sofaIds.add(catalog.clickItem(i));
            editor.selectedObjectWidth();
        }

        List<String> furnitureIds = savedFurnitureIds(editor.projectKey());
        Assert.assertEquals(furnitureIds.stream().sorted().toList(), sofaIds.stream().sorted().toList(),
                "Saved sofas differ from the added ones");
    }
}
