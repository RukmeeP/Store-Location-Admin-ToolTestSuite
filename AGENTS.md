# AGENTS.md

## Project snapshot
- Java 17 + Maven Playwright UI automation suite for the Store Locations Admin portal; the codebase is mostly end-to-end browser tests, not application code.
- Source is split unusually: reusable helpers live in `src/main/java`, but everything is in the default package (no `package` declarations), so new classes should match that layout unless you refactor broadly.
- Reusable helpers are split across source roots: shared login reuse lives in `src/test/java/LoginAndDashboardTest.java`, while shared runtime state is in `src/main/java/TestDataContext.java` and date/store-number helpers are in `src/main/java/Utility.java`.

## Core automation flow
- `LoginAndDashboardTest.loginAndVerify(Page)` is the shared login bootstrap used by the JUnit store flows; it navigates to `url`, completes Microsoft login, and asserts the dashboard links are visible.
- Store creation/edit tests such as `src/test/java/CreateSainsburysMainStoreTest.java` and `src/test/java/CreateSainsburysLocalStoreTest.java` keep one Playwright `Page` alive for the whole class via `@BeforeAll`/`@AfterAll`, then run ordered steps with `@TestMethodOrder(OrderAnnotation.class)` and `@Execution(SAME_THREAD)`.
- `src/test/java/CreateSainsburysPFSStoreTest.java` depends on a previously created store number from `TestDataContext`; that context is persisted to `target/test-context.properties`, so tests communicate across classes via file-backed static state.
- Typical data flow is: load `src/test/resources/test-data.properties` → log in once → create/edit store via accessible selectors → navigate directly to `store/sainsburys/<storeNumber>` for verification.

## Conventions worth preserving
- Prefer Playwright ARIA/test-id locators over CSS: e.g. `getByRole(...)`, `getByTestId(...)`, then assert end state with `assertThat(...)`.
- Follow the existing session-sharing pattern for multi-step flows; do not add per-test browser startup if the class represents one create/edit journey.
- Use `Utility.getRandomFourDigitNumber()` for generated store numbers; it cycles from `8500` upward and is reused across store-creation classes.
- Use `Utility.formatDateWithSuffix(...)` / `prepareDateAndAdvanceIfNeeded(...)` when interacting with date pickers; date buttons are selected by their rendered accessible name (for example `"Saturday, 7th March"`).
- Persist cross-test artifacts through `TestDataContext` when one class must feed another (Main/Local → PFS).

## Mixed test styles
- The dominant maintainable pattern is the JUnit lifecycle-based classes (`CreateSainsburysMainStoreTest`, `CreateSainsburysLocalStoreTest`, `CreateSainsburysPFSStoreTest`).
- There are also ad hoc `public static void main` scripts such as `src/test/java/BulkEditAddFacilityTest.java`, `src/test/java/CreateSainsburysTMStoreFMviewTest.java`, and `src/test/java/EditSainsburysLocalStoreTest.java`; treat these as one-off/manual utilities unless you are intentionally extending that style.
- `src/test/java/DeleteTestCategoriesTest.java` is another special case: it uses `@UsePlaywright` but still manually creates its own browser and performs destructive cleanup in a loop.

## Running and reporting
- Verified build command: `mvn -DskipTests compile`.
- Standard test entrypoints are Maven/JUnit: `mvn test` or `mvn -Dtest=CreateSainsburysLocalStoreTest test`.
- Be careful with broad test runs: these tests hit real admin environments, create stores, and delete categories (`DeleteTestCategoriesTest`), so they are not harmless unit tests.
- Allure is wired in `pom.xml`; Surefire writes results to `Reports/allure-results` via `allure.results.directory`. Prefer that path over the older root `allure-results/` folder when inspecting fresh results.

## Environment and data caveats
- Runtime inputs live in `src/test/resources/test-data.properties` (URLs, store seed data, parent store number, contact details).
- Some tests still hardcode credentials and environment URLs inside test classes (`LoginAndDashboardTest`, `DeleteTestCategoriesTest`, `CreateSainsburysTMStoreFMviewTest`) instead of reading every value from properties; preserve this behavior unless you are intentionally cleaning it up across callers.
- Because selectors and assertions are tightly coupled to live UI text (`"Successfully created store"`, menu labels, exact store-type rows), even small wording changes in the app will break tests.

