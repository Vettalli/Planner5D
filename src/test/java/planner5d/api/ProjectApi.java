package planner5d.api;

import io.qameta.allure.Step;
import planner5d.framework.api.ApiClient;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

public class ProjectApi extends ApiClient {
    private final Map<String, String> cookies;

    public ProjectApi(Map<String, String> cookies) {
        this.cookies = cookies;
    }

    @Step("GET /api/project/{projectKey}")
    public Response getProject(String projectKey) {
        return spec().cookies(cookies).get("/api/project/{key}", projectKey);
    }

    @Step("Send {count} parallel GET /api/project/{projectKey} requests in virtual threads")
    public List<Response> getProjectInParallel(String projectKey, int count) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Response>> futures = IntStream.range(0, count)
                    .mapToObj(i -> executor.submit(() -> getProject(projectKey)))
                    .toList();
            return futures.stream().map(ProjectApi::resultOf).toList();
        }
    }

    private static Response resultOf(Future<Response> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Parallel request failed", e.getCause());
        }
    }

    public static List<String> itemIds(Response projectResponse, String className) {
        return projectResponse.jsonPath().getList(
                "items[0].data.items.items.flatten().findAll { it.className == '" + className + "' }.id",
                String.class);
    }
}
