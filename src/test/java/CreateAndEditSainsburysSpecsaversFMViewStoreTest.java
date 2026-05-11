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
 * JUnit test for creating and editing Sainsburys Specsavers stores using Playwright.
 * Uses parent store number from TestDataContext (created by other test classes).
 * Automates Specsavers store creation and edit operations with session persistence.
 */
@DisplayName("Sainsbury's Specsavers Store Create and Edit Flow Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Execution(ExecutionMode.SAME_THREAD)
@Tag("ui")
public class CreateAndEditSainsburysSpecsaversFMViewStoreTest {
    private static final int PAGE_TIMEOUT = 60000;
    private static final int NAVIGATION_TIMEOUT = 60000;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private int parentStoreNumber;
    private int specsaversStoreNumber;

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
        if ("SPECSAVERS".equalsIgnoreCase(contextStoreType)) {
            String configuredParentStoreNumber = testData.getProperty("parentStoreNumber", "").trim();
            if (configuredParentStoreNumber.isEmpty()) {
                throw new RuntimeException(
                        "TestDataContext currently holds a Specsavers store and no fallback parentStoreNumber is set in test-data.properties"
                );
            }
            try {
                parentStoreNumber = Integer.parseInt(configuredParentStoreNumber);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid parentStoreNumber in test-data.properties: " + configuredParentStoreNumber, e);
            }
            println("[CreateAndEditSainsburysSpecsaversStoreTest] Context has Specsavers store; using parentStoreNumber from test-data.properties: " + parentStoreNumber);
        } else {
            parentStoreNumber = TestDataContext.getStoreNumber();
            println("[CreateAndEditSainsburysSpecsaversStoreTest] Parent store number from context: " + parentStoreNumber);
        }

        TestDataContext.printContext();

        // Specsavers stores use a prefix (1061) concatenated with parent store number, not a random number
        String specsaversStorePrefix = testData.getProperty("SpecsaversStorePrefix", "1061");
        specsaversStoreNumber = Integer.parseInt(specsaversStorePrefix + parentStoreNumber);
        println("[CreateAndEditSainsburysSpecsaversStoreTest] Generated Specsavers store number: " + specsaversStoreNumber);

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
    @DisplayName("Create Sainsburys Specsavers Store Test")
    @Tag("smoke")
    void testCreateSainsburysSpecsaversStore() {
        Properties testData = loadTestData();
        String specsaversStoreName = testData.getProperty("SpecsaversStoreName") + parentStoreNumber;

        println("[TEST] Starting Specsavers store creation with parent store: " + parentStoreNumber);

        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill(String.valueOf(parentStoreNumber));
        page.waitForTimeout(2000);
        // Click on the search result that contains the parent store number
        page.locator("li[role='option']").filter(new Locator.FilterOptions().setHasText(parentStoreNumber + " -")).click();
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + parentStoreNumber);

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create sub-store")).click();
        page.getByLabel("Select store type").selectOption("SPECSAVERS");
        page.getByLabel("Select type of substore to").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Create sub-store")).click();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill(specsaversStoreName);
        println("[TEST] Specsavers Store Name: " + specsaversStoreName + ", Store Number: " + specsaversStoreNumber);

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
        int daysOffset = Integer.parseInt(testData.getProperty("SpecsaversStoreOpenDateDaysOffset", "10"));
        LocalDate targetDate = LocalDate.now().plusDays(daysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();

        page.locator(".ds-c-box.ds-c-box--padding.contactDetailsContainer").first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully created store")).isVisible();

        // Keep the original Main/Local parent in TestDataContext so Specsavers reruns do not use a Specsavers as parent.
        println("[TEST] Specsavers Store #" + specsaversStoreNumber + " created without overwriting TestDataContext parent values");

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + specsaversStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Specsavers"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Full Store Name : " + specsaversStoreName))).isVisible();
    }

    @Test
    @Order(2)
    @DisplayName("Edit Sainsburys Specsavers Store Test")
    @Tag("smoke")
    void testEditSainsburysSpecsaversStore() {
        Properties testData = loadTestData();

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + specsaversStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Specsavers"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByLabel("Store Number :")).isVisible();

        // Click on Edit button to enable editing
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Specsavers"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();

        // Add Specsavers booking URL and contact details
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Specsavers Booking")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Specsavers Booking")).fill(testData.getProperty("SpecsaversBookingURL"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill(testData.getProperty("SpecsaversPublicTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill(testData.getProperty("SpecsaversPrivateTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill(testData.getProperty("SpecsaversStoreManager"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill(testData.getProperty("County"));
        page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits location from parent")).check();

        // Navigate to Commercial Operations tab and fill in details
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Commercial Operations")).click();
        page.getByTestId("pickingType").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText(testData.getProperty("SpecsaversPickingType")).click();
        page.getByTestId("delivery-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText(testData.getProperty("SpecsaversDeliveryPriority")).click();
        page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByTestId("weather-combobox").getByText(testData.getProperty("SpecsaversWeatherRegion")).click();

        // Navigate to Opening Times tab
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Opening Times")).first().click();
        page.locator("label").filter(new Locator.FilterOptions().setHasText("Inherits Opening times from")).click();

        // Navigate to Temporary closures tab
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
        page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits closed info from")).check();

        // Navigate to Exception Times tab and add exception
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Exception Times")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
        page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
        int exceptionDaysOffset = Integer.parseInt(testData.getProperty("SpecsaversExceptionDateDaysOffset", "17"));
        LocalDate targetDate = LocalDate.now().plusDays(exceptionDaysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Boxing Day").click();
        page.getByTestId("ClosedHour").getByLabel("").check();

        // Navigate to Customer Notice tab
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Customer Notice")).first().click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill(testData.getProperty("SpecsaversCustomerNotice"));

        // Navigate to Facilities tab and add services
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Facilities")).first().click();
        page.getByText("Adult Eye Tests").click();
        page.locator("label").filter(new Locator.FilterOptions().setHasText("Home eye tests")).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
        page.waitForTimeout(2000);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully updated store")).isVisible();

        // Verify all the updated details are visible on the store details page
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + specsaversStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Specsavers Booking: https://"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: " + testData.getProperty("SpecsaversStoreManager")))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: " + testData.getProperty("SpecsaversPickingType")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Priority"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: " + testData.getProperty("SpecsaversWeatherRegion")))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
        assertThat(page.getByLabel("Exception Times Table")).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: " + testData.getProperty("SpecsaversCustomerNotice")))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Specsavers Services"))).isVisible();
        assertThat(page.getByText("Adult Eye Tests")).isVisible();
        assertThat(page.getByText("Home eye tests")).isVisible();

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
