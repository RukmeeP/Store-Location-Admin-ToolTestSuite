import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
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
 * JUnit test for login and dashboard validation using Playwright.
 * Automates login and verifies dashboard elements for the admin portal.
 */
@DisplayName("Sainsbury's Superstore (main) create and Edit Flow Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Execution(ExecutionMode.SAME_THREAD)
@Tag("ui")
//@Disabled

public class CreateSainsburysMainStoreTest {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    int storeNumber = Utility.getRandomFourDigitNumber();

    // Increased timeout for page navigation (in milliseconds)
    private static final int PAGE_TIMEOUT = 60000; // 60 seconds
    private static final int NAVIGATION_TIMEOUT = 60000; // 60 seconds

    /**
     * Setup Playwright and browser once for all tests in this class.
     * Login is performed once and session is maintained across all test methods.
     */
    @BeforeAll
    void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        context = browser.newContext();
        page = context.newPage();

        // Set timeout for all page operations
        page.setDefaultTimeout(PAGE_TIMEOUT);
        page.setDefaultNavigationTimeout(NAVIGATION_TIMEOUT);

        // Login once at the start - session will be maintained for all tests
        LoginAndDashboardTest.loginAndVerify(page);
    }

    /**
     * Close browser and Playwright once after all tests in this class.
     */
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
    @DisplayName("Create Sainsburys Main Store Test")
    @Tag("smoke")
    void testCreateSainsburysMainStore() {

        Properties testData = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/test-data.properties")) {
            testData.load(fis);
        } catch (IOException e) {
        }
        // Session already established in @BeforeAll - no need to login again
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Sainsburys Supermarket").click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill(testData.getProperty("FullStoreName") + String.valueOf(storeNumber));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Number *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Number *")).fill(String.valueOf(storeNumber));
        println("Store number :" + String.valueOf(storeNumber));

        page.getByTestId("region-combobox").locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
        page.getByText("JS Region 02").click();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Like Store *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Like Store *")).fill(testData.getProperty("LikeStoreMain"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Handover Date*")).click();
        LocalDate targetDate = LocalDate.now().plusDays(3);
        String formattedDate = Utility.formatDateWithSuffix(targetDate);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
        targetDate = LocalDate.now().plusDays(5);
        formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 1 *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 1 *")).fill(testData.getProperty("Address1"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 2")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 2")).fill(testData.getProperty("Address2"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("City *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("City *")).fill(testData.getProperty("City"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Postcode *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Postcode *")).fill(testData.getProperty("postCodeMain"));
        page.getByTestId("country-combobox-input").click();
        page.getByText(testData.getProperty("CountryMain")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill(testData.getProperty("County"));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully created store")).isVisible();
        
        // Save store number and details to global context for use in other test classes
        TestDataContext.setStoreNumber(storeNumber);
        TestDataContext.setStoreType("Main");
        TestDataContext.setStoreCreated(true);
        println("[TEST] Store #" + storeNumber + " saved to global context");

        // Verify store details
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + storeNumber);
        assertThat(page.getByLabel("Store Number :")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Main"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByLabel("Store Number :")).isVisible();
        assertThat(page.getByLabel("Parent Store Number:")).isVisible();
        assertThat(page.getByLabel("ANA Number:")).isVisible();
        assertThat(page.getByLabel("Place ID:")).isVisible();
        assertThat(page.getByLabel("Full Store Name :")).isVisible();
        assertThat(page.getByLabel("Store Name (20 chars) :")).isVisible();
        assertThat(page.getByLabel("Store Name (7 chars):")).isVisible();
        assertThat(page.getByLabel("Store Name (3 chars):")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Full Store Name : Test main"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Address 1 : " + testData.getProperty("Address1")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Address 2: " + testData.getProperty("Address2")))).isVisible();
        page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("City : " + testData.getProperty("City"))).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Postcode : " + testData.getProperty("postCodeMain")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Country : " + testData.getProperty("CountryMain")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("County: " + testData.getProperty("County")))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Region: JS Region"))).isVisible();

    }

    @Test
    @Order(2)
    @DisplayName("Edit Sainsburys Main Store Test")
    @Tag("smoke")
    void testEditSainsburysMainStore() {

        Properties testData = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/test-data.properties")) {
            testData.load(fis);
        } catch (IOException e) {
        }
        // Session already established in @BeforeAll - no need to login again
        page.navigate(testData.getProperty("url") + "store/sainsburys/" + storeNumber);
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Main"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByLabel("Store Number :")).isVisible();

        // Click on Edit button to enable editing
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Main"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();
        assertThat(page.getByText("Place ID:")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("ANA Number:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Region: JS Region"))).isVisible();
        page.getByTestId("storecluster-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Destination Sainsbury's", new Page.GetByTextOptions().setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill(testData.getProperty("PublicTelephone"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill(testData.getProperty("PrivateTelephone"));
        page.getByTestId("policelist-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Cleveland Police").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill(testData.getProperty("StoreManager"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).fill(testData.getProperty("Latitude"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).fill(testData.getProperty("Longitude"));

        // Navigate to Commercial Operations tab and fill in details
        page.getByText("Commercial Operations").click();
        assertThat(page.getByText("Store Creation DateOpen")).isVisible();
        assertThat(page.getByText("Handover Date *Open")).isVisible();
        assertThat(page.getByText("Store Open Date *Open")).isVisible();
        assertThat(page.getByText("Closed DateOpen")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Current Status: to-be-opened"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Future Status: handover"))).isVisible();
        page.getByTestId("storeFormat-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByTestId("storeFormat-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Clear input")).click();
        page.getByText("Bells Convenience").click();
        page.getByTestId("pickingType").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Picking Centre").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Selling Area")).fill(testData.getProperty("SellingArea"));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Total Square Feet")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Total Square Feet")).fill(testData.getProperty("TotalSquareFeet"));
        assertThat(page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^VAT Region$")))).isVisible();
        assertThat(page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Currency$")))).isVisible();
        page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Language$"))).click();
        page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("East England", new Page.GetByTextOptions().setExact(true)).click();
        page.getByTestId("delivery-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Normal Priority").click();

        assertThat(page.locator("span").filter(new Locator.FilterOptions().setHasText("Opening Times")).first()).isVisible();
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Opening Times")).first().click();
        // Navigate to Temporary closures Times tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Closed On")).click();
        LocalDate targetDate = LocalDate.now().plusDays(8);
      //  String formattedDate = Utility.formatDateWithSuffix(targetDate);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Reopens On")).click();
        targetDate = LocalDate.now().plusDays(10);
        formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Description")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Description")).fill("closed");

        // Navigate to Exception Times tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Exception Times")).first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
        page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
         targetDate = LocalDate.now().plusDays(12);
         formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Bank Holiday").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).fill("08:00");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).fill("12:00");

        // adding another exception time
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
        page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).nth(1).getByTestId("Calendar-input-element").click();
        targetDate = LocalDate.now().plusDays(12);
        formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();
        page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).nth(1).click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("Bank Holiday")).locator("span").click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).nth(1).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Start time").setExact(true)).nth(1).fill("13:00");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).nth(1).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("End time").setExact(true)).nth(1).fill("16:00");

        // Navigate to Customer Notice tab and fill in details
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Customer Notice")).first().click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill("test to read");
        page.locator("span").filter(new Locator.FilterOptions().setHasText("Facilities")).first().click();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("assistance dogs welcome")).check();
        page.locator("label").filter(new Locator.FilterOptions().setHasText("Baskets on wheels")).click();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Blue badge parking")).check();
        page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Accepts Sainsburys Direct")).check();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.getByText("Successfully updated store")).isVisible();

        // Verify all the updated details are visible on the store details page
        page.navigate(testData.getProperty("url") + "store/SAINSBURYS/" + storeNumber);

        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: Store Manager"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Police Force Name: Cleveland"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Latitude:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Longitude:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Cluster Name:"))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
        assertThat(page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Store Format:Bells Convenience$"))).first()).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Selling Area:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: Picking Centre"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Total Square Feet:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: East England"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Normal"))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
        assertThat(page.getByText("Temporary ClosuresClosed On:")).isVisible();
        assertThat(page.getByText("Exception times only show on")).isVisible();
        assertThat(page.getByLabel("Exception Times Table")).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: test to read"))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Accessibility"))).isVisible();
        assertThat(page.getByText("assistance dogs welcome")).isVisible();
        assertThat(page.getByText("Baskets on wheels")).isVisible();
        assertThat(page.getByText("Blue badge parking")).isVisible();
        assertThat(page.getByText("Accepts Sainsburys Direct")).isVisible();
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create sub-store"))).isVisible();
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Audit History")).click();
        assertThat(page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName("Audit History"))).isVisible();
    }

}