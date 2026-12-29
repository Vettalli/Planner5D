package planner5d.tests.api;

import planner5d.support.EditorTestBase;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import planner5d.api.ProjectApi;
import planner5d.api.model.ProjectResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import planner5d.pages.CatalogPanel;
import planner5d.pages.EditorPage;

import java.util.List;

@Epic("API")
@Feature("Project data")
public class ProjectApiTest extends EditorTestBase {
    private static final int PARALLEL_REQUESTS = 10;

    @Test(description = "GET /api/project/{key} 10 seconds after adding a sofa returns the project with the sofa")
    public void projectDataContainsSofaAfter10Seconds() {
        EditorPage editor = openNewProject();
        CatalogPanel catalog = onPage(CatalogPanel.class);
        catalog.openSofas("Straight");
        String sofaId = catalog.clickItem(0);
        String projectKey = editor.projectKey();

        List<String> furnitureIds = savedFurnitureIds(projectKey);

        Assert.assertTrue(furnitureIds.contains(sofaId),
                "Project data does not contain sofa " + sofaId + ", furniture ids: " + furnitureIds);
    }

    @Test(description = "Parallel GET /api/project/{key} requests all return the project with the sofa")
    public void parallelRequestsReturnProjectWithSofa() {
        EditorPage editor = openNewProject();
        CatalogPanel catalog = onPage(CatalogPanel.class);
        catalog.openSofas("Straight");
        String sofaId = catalog.clickItem(0);
        String projectKey = editor.projectKey();
        Assert.assertTrue(savedFurnitureIds(projectKey).contains(sofaId), "Sofa " + sofaId + " was not saved");

        List<Response> responses =
                new ProjectApi(sessionCookies()).getProjectInParallel(projectKey, PARALLEL_REQUESTS);

        Assert.assertEquals(responses.size(), PARALLEL_REQUESTS);
        for (Response response : responses) {
            Assert.assertEquals(response.statusCode(), 200);
            ProjectResponse.Project project = response.as(ProjectResponse.class).project();
            Assert.assertEquals(project.hash(), projectKey, "Wrong project returned");
            Assert.assertEquals(project.furnitureIds(), List.of(sofaId));
        }
    }
}
