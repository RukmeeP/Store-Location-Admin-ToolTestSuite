import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Properties;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static java.sql.DriverManager.println;

/**
 * JUnit test for creating and editing Sainsburys Entertain Ordering stores using Playwright.
 * Uses parent store number from TestDataContext (created by other test classes).
 * Automates Entertain Ordering store creation and edit operations with session persistence.
 */
@DisplayName("Sainsbury's Entertain Ordering Store Create and Edit Flow Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Execution(ExecutionMode.SAME_THREAD)
@Tag("ui")
public class CreateSainsburysEntertainOrderingStoreTest {
    private static final int PAGE_TIMEOUT = 60000;
    private static final int NAVIGATION_TIMEOUT = 60000;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private int parentStoreNumber;
    private int entertainOrderingStoreNumber;

    @BeforeAll
    void setUp() {
        Properties testData = loadTestData();

        if (!TestDataContext.isStoreNumberSet()) {
            throw new RuntimeException(
                    "Parent store number not set in TestDataContext! " +
                            "Make sure you run a store creation test first (Main, Local, etc.)"
            );
        }

        String contextStoreType = TestDataContext.getStoreType();
        if ("ENTERTAIN_ORDERING".equalsIgnoreCase(contextStoreType)) {
            String configuredParentStoreNumber = testData.getProperty("parentStoreNumber", "").trim();
            if (configuredParentStoreNumber.isEmpty()) {
                throw new RuntimeException(
                        "TestDataContext currently holds an Entertain Ordering store and no fallback parentStoreNumber is set in test-data.properties"
                );
            }
            try {
                parentStoreNumber = Integer.parseInt(configuredParentStoreNumber);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid parentStoreNumber in test-data.properties: " + configuredParentStoreNumber, e);
            }
            println("[CreateSainsburysEntertainOrderingStoreTest] Context has Entertain Ordering store; using parentStoreNumber from test-data.properties: " + parentStoreNumber);
        } else {
            parentStoreNumber = TestDataContext.getStoreNumber();
            println("[CreateSainsburysEntertainOrderingStoreTest] Parent store number from context: " + parentStoreNumber);
        }

        TestDataContext.printContext();

        // Entertain Ordering stores use a prefix (1081) concatenated with parent store number, not a random number
        String entertainOrderingStorePrefix = testData.getProperty("EntertainOrderingStorePrefix", "1041");
        entertainOrderingStoreNumber = Integer.parseInt(entertainOrderingStorePrefix + parentStoreNumber);
        println("[CreateSainsburysEntertainOrderingStoreTest] Generated Entertain Ordering store number: " + entertainOrderingStoreNumber);

        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        context = browser.newContext();
        page = context.newPage();
        page.setDefaultTimeout(PAGE_TIMEOUT);
        page.setDefaultNavigationTimeout(NAVIGATION_TIMEOUT);

        LoginAndDashboardTest.loginAndVerify(page);
    }

    @AfterAll
    void tearDown() {
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    @Order(1)
    @DisplayName("Create Sainsburys Entertain Ordering Store Test")
    @Tag("smoke")
    void testCreateSainsburysEntertainOrderingStore() {
        Properties testData = loadTestData();
        String entertainOrderingStoreName = testData.getProperty("EntertainOrderingStoreName") + parentStoreNumber;

        println("[TEST] Starting Entertain Ordering store creation with parent store: " + parentStoreNumber);

        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill(String.valueOf(parentStoreNumber));
        page.waitForTimeout(2000);
        // Click on the search result that contains the parent store number
        page.locator("li[role='option']").filter(new Locator.FilterOptions().setHasText(parentStoreNumber + " - " + testData.getProperty("FullStoreName"))).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create sub-store")).click();
        page.getByLabel("Select store type").selectOption("ENTERTAIN_ORDERING");
        page.getByLabel("Select type of substore to").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Create sub-store")).click();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill(entertainOrderingStoreName);
        println("[TEST] Entertain Ordering Store Name: " + entertainOrderingStoreName + ", Store Number: " + entertainOrderingStoreNumber);

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
        int daysOffset = Integer.parseInt(testData.getProperty("EntertainOrderingStoreOpenDateDaysOffset", "12"));
        LocalDate targetDate = LocalDate.now().plusDays(daysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();

        assertThat(page.getByText("Successfully created store")).isVisible();

        // Keep the original Main/Local parent in TestDataContext so Entertain Ordering reruns do not use an Entertain Ordering as parent.
        println("[TEST] Entertain Ordering Store #" + entertainOrderingStoreNumber + " created without overwriting TestDataContext parent values");

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + entertainOrderingStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Entertain Ordering"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Full Store Name : " + entertainOrderingStoreName))).isVisible();
    }

    @Test
    @Order(2)
    @DisplayName("Edit Sainsburys Entertain Ordering Store Test")
    @Tag("smoke")
    void testEditSainsburysEntertainOrderingStore() {
        Properties testData = loadTestData();

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + entertainOrderingStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Entertain Ordering"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByLabel("Store Number :")).isVisible();

        // Click on Edit button to enable editing
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Entertain Ordering"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();

        // Add Entertain Ordering website and contact details
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill(testData.getProperty("EntertainOrderingPublicTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill(testData.getProperty("EntertainOrderingPrivateTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill(testData.getProperty("EntertainOrderingStoreManager"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill(testData.getProperty("County"));
        page.getByTestId("policelist-combobox-input").click();
        page.getByText(testData.getProperty("PoliceForce")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).fill(testData.getProperty("Latitude"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).fill(testData.getProperty("Longitude"));
        page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits location from parent")).check();

        // Navigate to Commercial Operations tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Commercial Operations")).first().click();
        page.getByTestId("pickingType").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText(testData.getProperty("EntertainOrderingPickingType")).click();
        page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText(testData.getProperty("EntertainOrderingWeatherRegion")).click();
        page.getByTestId("delivery-combobox-input").click();
        page.getByText(testData.getProperty("EntertainOrderingDeliveryPriority")).click();

        // Navigate to Opening Times tab
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Opening Times")).click();
        page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits Opening times from")).check();

        // Navigate to Temporary closures tab
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
        page.locator("label").filter(new Locator.FilterOptions().setHasText("Inherits closed info from")).click();

        // Navigate to Exception Times tab and add exception
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Exception Times")).first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
        page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
        int exceptionDaysOffset = Integer.parseInt(testData.getProperty("EntertainOrderingExceptionDateDaysOffset", "18"));
        LocalDate targetDate = LocalDate.now().plusDays(exceptionDaysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Bank Holiday").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).fill("10:00");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).fill("18:00");

        // Navigate to Customer Notice tab
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Customer Notice")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill(testData.getProperty("EntertainOrderingCustomerNotice"));

        // Navigate to Facilities tab and add entertain ordering services
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Facilities")).click();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Entertainment")).check();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Party Ordering")).check();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully updated store")).isVisible();

        // Verify all the updated details are visible on the store details page
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + entertainOrderingStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: " + testData.getProperty("EntertainOrderingStoreManager")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Police Force Name:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Latitude:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Longitude:"))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: " + testData.getProperty("EntertainOrderingPickingType")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: " + testData.getProperty("EntertainOrderingWeatherRegion")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Priority"))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
        assertThat(page.getByLabel("Exception Times Table")).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: " + testData.getProperty("EntertainOrderingCustomerNotice")))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
        assertThat(page.getByText("Entertainment", new Page.GetByTextOptions().setExact(true))).isVisible();
        assertThat(page.getByText("Party Ordering")).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Audit History")).click();
        assertThat(page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName("Audit History"))).isVisible();
    }

    private Properties loadTestData() {
        Properties testData = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/test-data.properties")) {
            testData.load(fis);
            return testData;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test data properties", e);
        }
    }
}

