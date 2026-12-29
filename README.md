# Planner 5D test automation

UI and API tests for the [Planner 5D](https://planner5d.com) editor.

**Stack:** Java 21, Maven, TestNG, Playwright, RestAssured, Allure.

## Run

```
mvn clean test                                  all tests, without browser windows
mvn clean test -Dheadless=false -Dslow.mo=500   watch the browser, with a pause between actions
mvn clean test -Dbrowser=firefox                chromium | chrome | edge | firefox
mvn test "-Dtest=SofaEditorTest"                one class
mvn allure:serve                                open the report
```

**Requirements:** JDK 21 or newer (`JAVA_HOME` must point to it) and internet access. Maven does not have to be
installed: use `./mvnw` (Linux, macOS) or `mvnw.cmd` (Windows) instead of `mvn`. Playwright downloads its browsers on the
first run. No account or manual setup is needed. On a fresh Linux machine Chromium may also need system libraries;
Playwright prints the list if any are missing.

Settings are in `src/test/resources/config.properties`. Any of them can be overridden with `-D<key>=<value>`.

## Project structure

```
src/main/java/planner5d/framework     reusable code, knows nothing about Planner 5D pages
  api                                 ApiClient (base URL, cookies, Allure attachments without secrets)
  browser                             BrowserFactory, BrowserSession (one browser per test), Cookies
  concurrent                          VirtualThreads.runInParallel
  config                              Config: -D option > environment variable > config.properties
  mail                                Mailbox: mail.tm, Guerrilla Mail as a fallback
  pages                               BasePage, PageFactory
src/test/java/planner5d
  api, api/model                      Planner 5D API clients and response models
  pages                               page objects and Popups (closes pop-up windows when they appear)
  support                             BaseTest, EditorTestBase, SignUpFlow, SharedAccount
  listeners                           logging, screenshots, Allure environment, critical-test skip
  tests/api, tests/ui                 the tests
```

## What is covered

| Task | Test |
|---|---|
| 1. Clicking a sofa in the catalog adds it to the project | `SofaEditorTest.clickingSofaAddsItToProject` |
| 2. The added sofa is visible in 3D mode | `SofaEditorTest.addedSofaIsVisibleIn3D` |
| 3. The project data API returns the sofa after 10 seconds | `ProjectApiTest.projectDataContainsSofaAfter10Seconds` |
| 4. More ideas: 10 parallel API requests all return the sofa (virtual threads) | `ProjectApiTest.parallelRequestsReturnProjectWithSofa` |
| 4. More ideas: several different sofas are saved | `SofaProjectTest.severalSofasAreAddedToProject` |
| 4. More ideas: a deleted sofa is removed from the project | `SofaProjectTest.deletedSofaIsRemovedFromProject` |
| 4. More ideas: sign-in with an email code and with a resent code | `LoginTest` |
| 4. More ideas: session, anonymous user, editor access, home page | `UserApiTest`, `AuthTest`, `HomePageTest` |

## Decisions

**Sign-in.** Every run creates a disposable mailbox and a new Planner 5D account, so runs do not depend on earlier data.
The mailbox comes from [mail.tm](https://mail.tm); if it is not available, from [Guerrilla Mail](https://www.guerrillamail.com)
(`mail.provider=auto | mailtm | guerrilla`). `SignUpFlow` holds the sign-up steps. `SharedAccount` signs up once per run and
the other tests reuse its cookies; `LoginTest` signs up in each test. Every editor test starts with a new project.

**Pop-up windows.** The site shows a cookie banner, PRO trial offers (several designs) and editor tips at different moments.
`Popups` registers Playwright locator handlers, so a window is closed when it gets in the way of the next action, and tests
do not wait for windows that may never appear. After sign-up the offer blocks the redirect, so `LoginPage.waitForSignedIn`
closes it explicitly.

**Response models.** API responses are read into records (`ProjectResponse`, `User`), so tests work with
`project.furnitureIds()` rather than JSON paths.

**Which API to call.** The editor project key is in the page URL (`/editor?key=...`). `GET /api/project/{key}` with the
session cookies returns the project. Furniture is stored there as `className: "Ns"` with the catalog model id.
The endpoint was found by watching the site's network requests; it is not a documented public API.

**Virtual threads.** `VirtualThreads.runInParallel` runs tasks in virtual threads
(`Executors.newVirtualThreadPerTaskExecutor`). `ProjectApi.getProjectInParallel` uses it to send parallel requests.

**How a sofa is recognised.** By its catalog id, read from the clicked item, not by name or picture:

- test 1 checks the selected object's properties and looks for the id among the furniture in the editor's project;
- test 2 finds the sofa in the 3D scene and checks that it is inside the camera view;
- test 3 waits 10 seconds, sends one request and checks the project key and the sofa id in the JSON.

**Selectors.** `data-testid` is used where it exists and is unique, and `data-rum-target` on the sign-in screens. The
rest use the visible text, title or class. The 3D button is found by its visible text, because its `data-testid` belongs
to a hidden copy of the button.

**Report.** Failed UI tests have a screenshot and the page URL attached. API requests and responses are attached without
cookies, and tokens in responses are masked.

## Limitations

- Tests run against the production site and need mail.tm or Guerrilla Mail to be available.
- The editor draws on a canvas, so tests 1 and 2 read the editor's internal JavaScript objects. These may change
  with a site release.
- The site shows different PRO offer designs; a new design may need a new selector in `Popups`.
- Test 2 does not compare pixels and does not detect a sofa hidden behind another object.
- The sofa tests use the first free models in the "Straight" category, not every sofa in the catalog.
