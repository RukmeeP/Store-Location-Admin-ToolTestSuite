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
 * JUnit test for creating and editing Sainsburys Restaurant stores using Playwright.
 * Uses parent store number from TestDataContext (created by other test classes).
 * Automates Restaurant store creation and edit operations with session persistence.
 */
@DisplayName("Sainsbury's Restaurant Store Create and Edit Flow Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Execution(ExecutionMode.SAME_THREAD)
@Tag("ui")
public class CreateSainsburysRestaurantStoreTest {
    private static final int PAGE_TIMEOUT = 60000;
    private static final int NAVIGATION_TIMEOUT = 60000;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private int parentStoreNumber;
    private int restaurantStoreNumber;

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
        if ("RESTAURANT".equalsIgnoreCase(contextStoreType)) {
            String configuredParentStoreNumber = testData.getProperty("parentStoreNumber", "").trim();
            if (configuredParentStoreNumber.isEmpty()) {
                throw new RuntimeException(
                        "TestDataContext currently holds a Restaurant store and no fallback parentStoreNumber is set in test-data.properties"
                );
            }
            try {
                parentStoreNumber = Integer.parseInt(configuredParentStoreNumber);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid parentStoreNumber in test-data.properties: " + configuredParentStoreNumber, e);
            }
            println("[CreateSainsburysRestaurantStoreTest] Context has Restaurant store; using parentStoreNumber from test-data.properties: " + parentStoreNumber);
        } else {
            parentStoreNumber = TestDataContext.getStoreNumber();
            println("[CreateSainsburysRestaurantStoreTest] Parent store number from context: " + parentStoreNumber);
        }

        TestDataContext.printContext();

        // Restaurant stores use a prefix (1071) concatenated with parent store number, not a random number
        String restaurantStorePrefix = testData.getProperty("RestaurantStorePrefix", "1012");
        restaurantStoreNumber = Integer.parseInt(restaurantStorePrefix + parentStoreNumber);
        println("[CreateSainsburysRestaurantStoreTest] Generated Restaurant store number: " + restaurantStoreNumber);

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
    @DisplayName("Create Sainsburys Restaurant Store Test")
    @Tag("smoke")
    void testCreateSainsburysRestaurantStore() {
        Properties testData = loadTestData();
        String restaurantStoreName = testData.getProperty("RestaurantStoreName") + parentStoreNumber;

        println("[TEST] Starting Restaurant store creation with parent store: " + parentStoreNumber);

        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill(String.valueOf(parentStoreNumber));
        page.waitForTimeout(2000);
        // Click on the search result that contains the parent store number
         page.locator("li[role='option']").filter(new Locator.FilterOptions().setHasText(parentStoreNumber + " - Test main")).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create sub-store")).click();
        page.getByLabel("Select store type").selectOption("RESTAURANT");
        page.getByLabel("Select type of substore to").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Create sub-store")).click();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill(restaurantStoreName);
        println("[TEST] Restaurant Store Name: " + restaurantStoreName + ", Store Number: " + restaurantStoreNumber);

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
        int daysOffset = Integer.parseInt(testData.getProperty("RestaurantStoreOpenDateDaysOffset", "10"));
        LocalDate targetDate = LocalDate.now().plusDays(daysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByTestId("region-combobox").locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
        page.getByText(testData.getProperty("Region", "JS Region 02")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 1 *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 1 *")).fill(testData.getProperty("Address1"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 2")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 2")).fill(testData.getProperty("Address2"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("City *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("City *")).fill(testData.getProperty("City"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Postcode *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Postcode *")).fill(testData.getProperty("Postcode"));
        page.getByTestId("country-combobox-input").click();
        page.getByText(testData.getProperty("Country")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill(testData.getProperty("County"));

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();

        assertThat(page.getByText("Successfully created store")).isVisible();

        // Keep the original Main/Local parent in TestDataContext so Restaurant reruns do not use a Restaurant as parent.
        println("[TEST] Restaurant Store #" + restaurantStoreNumber + " created without overwriting TestDataContext parent values");

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + restaurantStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Restaurant"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Full Store Name : " + restaurantStoreName))).isVisible();
    }

    @Test
    @Order(2)
    @DisplayName("Edit Sainsburys Restaurant Store Test")
    @Tag("smoke")
    void testEditSainsburysRestaurantStore() {
        Properties testData = loadTestData();

        page.navigate(testData.getProperty("url") + "store/sainsburys/" + restaurantStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Restaurant"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByLabel("Store Number :")).isVisible();

        // Click on Edit button to enable editing
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Restaurant"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();

        // Add Restaurant website and contact details
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Website")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Website")).fill(testData.getProperty("RestaurantWebsite"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill(testData.getProperty("RestaurantPublicTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill(testData.getProperty("RestaurantPrivateTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill(testData.getProperty("RestaurantStoreManager"));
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
        page.getByText(testData.getProperty("RestaurantPickingType")).click();
        page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText(testData.getProperty("RestaurantWeatherRegion")).click();
        page.getByTestId("delivery-combobox-input").click();
        page.getByText(testData.getProperty("RestaurantDeliveryPriority")).click();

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
        int exceptionDaysOffset = Integer.parseInt(testData.getProperty("RestaurantExceptionDateDaysOffset", "15"));
        LocalDate targetDate = LocalDate.now().plusDays(exceptionDaysOffset);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Bank Holiday").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).fill("09:00");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).fill("17:00");

        // Navigate to Customer Notice tab
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Customer Notice")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill(testData.getProperty("RestaurantCustomerNotice"));

        // Navigate to Facilities tab and add restaurant services
        page.locator("summary").filter(new Locator.FilterOptions().setHasText("Facilities")).click();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Bakery")).check();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Pizza counter")).check();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Salad Bar")).check();


        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully updated store")).isVisible();

        // Verify all the updated details are visible on the store details page
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + restaurantStoreNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Website:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: " + testData.getProperty("RestaurantStoreManager")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Police Force Name:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Latitude:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Longitude:"))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: " + testData.getProperty("RestaurantPickingType")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: " + testData.getProperty("RestaurantWeatherRegion")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Showcase"))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
        assertThat(page.getByLabel("Exception Times Table")).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: " + testData.getProperty("RestaurantCustomerNotice")))).isVisible();

        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
        assertThat(page.getByText("Bakery")).isVisible();
        assertThat(page.getByText("Pizza counter")).isVisible();
        assertThat(page.getByText("Salad Bar")).isVisible();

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

