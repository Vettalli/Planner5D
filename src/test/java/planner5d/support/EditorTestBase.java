package planner5d.support;

import com.microsoft.playwright.options.Cookie;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import planner5d.api.ProjectApi;
import planner5d.framework.config.Config;
import org.testng.Assert;
import planner5d.pages.EditorPage;
import planner5d.pages.ProjectsPage;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class EditorTestBase extends BaseTest {

    protected EditorPage openNewProject() {
        ProjectsPage projects = onPage(ProjectsPage.class);
        projects.openSpaces();
        projects.openFloorPlans();
        projects.clickFromScratch();

        EditorPage editor = onPage(EditorPage.class);
        editor.waitLoaded();
        return editor;
    }

    protected List<String> savedFurnitureIds(String projectKey) {
        long delayMs = Config.projectSaveDelay().toMillis();
        Allure.step("Wait " + delayMs / 1000 + " s for project autosave", () -> Thread.sleep(delayMs));

        Response response = new ProjectApi(sessionCookies()).getProject(projectKey);
        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("items[0].hash"), projectKey, "Wrong project returned");
        return ProjectApi.itemIds(response, "Ns");
    }

    protected Map<String, String> sessionCookies() {
        return getPage().context().cookies().stream()
                .filter(c -> c.domain.contains("planner5d.com"))
                .collect(Collectors.toMap(c -> c.name, c -> c.value, (a, b) -> b));
    }
}
