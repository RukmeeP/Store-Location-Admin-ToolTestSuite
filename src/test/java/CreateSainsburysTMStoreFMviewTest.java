import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Properties;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static java.sql.DriverManager.println;

/**
 * JUnit test for creating and editing Sainsburys TM (Travel Money) stores using Playwright.
 * Uses parent store number from TestDataContext (created by other test classes).
 * Automates TM store creation and edit operations with session persistence.
 */
@DisplayName("Sainsbury's TM Store Create and Edit Flow Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Execution(ExecutionMode.SAME_THREAD)
@Tag("ui")
public class CreateSainsburysTMStoreFMviewTest {
    private static final int PAGE_TIMEOUT = 60000;
    private static final int NAVIGATION_TIMEOUT = 60000;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private int parentStoreNumber;
    private int tmStoreNumber;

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
        if ("TM".equalsIgnoreCase(contextStoreType)) {
            String configuredParentStoreNumber = testData.getProperty("parentStoreNumber", "").trim();
            if (configuredParentStoreNumber.isEmpty()) {
                throw new RuntimeException(
                        "TestDataContext currently holds a TM store and no fallback parentStoreNumber is set in test-data.properties"
                );
            }
            try {
                parentStoreNumber = Integer.parseInt(configuredParentStoreNumber);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid parentStoreNumber in test-data.properties: " + configuredParentStoreNumber, e);
            }
            println("[CreateSainsburysTMStoreFMviewTest] Context has TM store; using parentStoreNumber from test-data.properties: " + parentStoreNumber);
        } else {
            parentStoreNumber = TestDataContext.getStoreNumber();
            println("[CreateSainsburysTMStoreFMviewTest] Parent store number from context: " + parentStoreNumber);
        }

        TestDataContext.printContext();

        // TM stores use a prefix (1011) concatenated with parent store number, not a random number
        String tmStorePrefix = testData.getProperty("TMStorePrefix", "1011");
        tmStoreNumber = Integer.parseInt(tmStorePrefix + parentStoreNumber);
        println("[CreateSainsburysTMStoreFMviewTest] Generated TM store number: " + tmStoreNumber);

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
    @DisplayName("Create Sainsburys TM Store Test")
    @Tag("smoke")
    void testCreateSainsburysTMStore() {
        Properties testData = loadTestData();
        String tmStoreName = testData.getProperty("TMStoreName") + parentStoreNumber;

        println("[TEST] Starting TM store creation with parent store: " + parentStoreNumber);

        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill(String.valueOf(parentStoreNumber));
        page.waitForTimeout(2000);
        // Click on the search result that contains the parent store number
        page.locator("li[role='option']").filter(new Locator.FilterOptions().setHasText(parentStoreNumber + " -")).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create sub-store")).click();
        page.getByLabel("Select store type").selectOption("TM");
        page.getByLabel("Select type of substore to").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Create sub-store")).click();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill(tmStoreName);
        println("[TEST] TM Store Name: " + tmStoreName + ", Store Number: " + tmStoreNumber);

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
        int daysOffset = Integer.parseInt(testData.getProperty("TMStoreOpenDateDaysOffset", "10"));
        LocalDate targetDate = LocalDate.now().plusDays(daysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();

        page.locator(".ds-c-box.ds-c-box--padding.contactDetailsContainer").first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully created store")).isVisible();

        // Keep the original Main/Local parent in TestDataContext so TM reruns do not use a TM as parent.
        println("[TEST] TM Store #" + tmStoreNumber + " created without overwriting TestDataContext parent values");

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + tmStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Travel Money"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Full Store Name : " + tmStoreName))).isVisible();
    }

    @Test
    @Order(2)
    @DisplayName("Edit Sainsburys TM Store Test")
    @Tag("smoke")
    void testEditSainsburysTMStore() {
        Properties testData = loadTestData();

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + tmStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Travel Money"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByLabel("Store Number :")).isVisible();

        // Click on Edit button to enable editing
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Travel Money"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();

        // Add contact details
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Website")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Website")).fill("https://www.testtm.co.uk");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill(testData.getProperty("PublicTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill(testData.getProperty("PrivateTelephone"));
        page.getByTestId("policelist-combobox-input").click();
        page.getByText(testData.getProperty("PoliceForce")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill(testData.getProperty("StoreManager"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).fill(testData.getProperty("Latitude"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).fill(testData.getProperty("Longitude"));

        // Navigate to Commercial Operations tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Commercial Operations")).first().click();
        page.getByTestId("pickingType").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Picking Centre").click();
        page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText(testData.getProperty("WeatherRegion")).click();
        page.getByTestId("delivery-combobox-input").click();
        page.getByText(testData.getProperty("DeliveryPriority")).click();

        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Opening Times")).click();
        page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits Opening times from")).check();

        // Navigate to Temporary closures Times tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
        page.locator("label").filter(new Locator.FilterOptions().setHasText("Inherits closed info from")).click();

        // Navigate to Exception Times tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Exception Times")).first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
        page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
        LocalDate targetDate = LocalDate.now().plusDays(12);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Bank Holiday").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).fill("08:00");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).fill("12:00");

        // Navigate to Customer Notice tab and fill in details
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Customer Notice")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill(testData.getProperty("CustomerNotice"));

        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Facilities")).click();
        page.getByText("Travel Agents").click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully updated store")).isVisible();

        // Verify all the updated details are visible on the store details page
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + tmStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Website: https://www.testtm."))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Police Force Name: Avon and"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: " + testData.getProperty("StoreManager")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Longitude: -"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Latitude:"))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: " + testData.getProperty("PickingType")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: " + testData.getProperty("WeatherRegion")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Showcase"))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
        assertThat(page.getByLabel("Exception Times Table")).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: " + testData.getProperty("CustomerNotice")))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Services"))).isVisible();
        assertThat(page.getByText("Travel Agents")).isVisible();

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
