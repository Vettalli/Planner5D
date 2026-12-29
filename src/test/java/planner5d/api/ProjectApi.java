package planner5d.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import planner5d.api.model.ProjectResponse;
import planner5d.framework.api.ApiClient;
import planner5d.framework.concurrent.VirtualThreads;

import java.util.List;
import java.util.Map;

public class ProjectApi extends ApiClient {

    public ProjectApi(Map<String, String> cookies) {
        super(cookies);
    }

    @Step("GET /api/project/{projectKey}")
    public Response getProject(String projectKey) {
        return request().get("/api/project/{key}", projectKey);
    }

    @Step("GET /api/project/{projectKey} and read the project")
    public ProjectResponse.Project readProject(String projectKey) {
        return getProject(projectKey).then().statusCode(200).extract().as(ProjectResponse.class).project();
    }

    @Step("Send {count} parallel GET /api/project/{projectKey} requests in virtual threads")
    public List<Response> getProjectInParallel(String projectKey, int count) {
        return VirtualThreads.runInParallel(count, i -> getProject(projectKey));
    }
}
