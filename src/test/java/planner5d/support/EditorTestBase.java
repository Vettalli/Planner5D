package planner5d.support;

import io.qameta.allure.Allure;
import planner5d.api.ProjectApi;
import planner5d.api.model.ProjectResponse;
import planner5d.framework.browser.Cookies;
import planner5d.framework.config.Config;
import org.testng.Assert;
import planner5d.pages.EditorPage;
import planner5d.pages.ProjectsPage;

import java.util.List;
import java.util.Map;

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

        ProjectResponse.Project project = new ProjectApi(sessionCookies()).readProject(projectKey);
        Assert.assertEquals(project.hash(), projectKey, "Wrong project returned");
        return project.furnitureIds();
    }

    protected Map<String, String> sessionCookies() {
        return Cookies.toMap(getPage().context().cookies(Config.uiBaseUrl()));
    }
}
