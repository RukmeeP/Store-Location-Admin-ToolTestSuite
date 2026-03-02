
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static java.sql.DriverManager.println;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

/**
 * JUnit test for creating Sainsburys PFS (Petrol Station) stores using Playwright.
 * Uses parent store number from TestDataContext (created by other test classes).
 * Automates PFS store creation with session persistence and dynamic test data.
 */
@DisplayName("Sainsbury's PFS Store Create Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Execution(ExecutionMode.SAME_THREAD)
@Tag("ui")

public class CreateSainsburysPFSStoreTest {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    private int parentStoreNumber; // Retrieved from TestDataContext
    private int pfsStoreNumber; // Generated for PFS store

    // Increased timeout for page navigation (in milliseconds)
    private static final int PAGE_TIMEOUT = 60000; // 60 seconds
    private static final int NAVIGATION_TIMEOUT = 60000; // 60 seconds

    /**
     * Setup Playwright and browser once for all tests in this class.
     * Login is performed once and session is maintained across all test methods.
     */
    @BeforeAll
    void setUp() {
        // Check if parent store number is available in context
        if (!TestDataContext.isStoreNumberSet()) {
            throw new RuntimeException(
                "Parent store number not set in TestDataContext! " +
                "Make sure you run a store creation test first (Main, Local, etc.)"
            );
        }

        // Retrieve parent store number from global context
        parentStoreNumber = TestDataContext.getStoreNumber();
        println("[CreateSainsburysPFSStoreTest] Parent store number from context: " + parentStoreNumber);

        // Print context for debugging
        TestDataContext.printContext();

        // Generate random PFS store number
        pfsStoreNumber = Utility.getRandomFourDigitNumber();
        println("[CreateSainsburysPFSStoreTest] Generated PFS store number: " + pfsStoreNumber);

        // Setup browser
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
    @DisplayName("Create Sainsburys PFS Store Test")
    @Tag("smoke")
    void testCreateSainsburysPFSStore() {
        // Load test data from properties file
        Properties testData = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/test-data.properties")) {
            testData.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test data properties", e);
        }

        println("[TEST] Starting PFS store creation with parent store: " + parentStoreNumber);

        // Session already established in @BeforeAll - no need to login again
        // Open menu and select Petrol Station
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Open menu")).click();
        page.getByText("Petrol Station").click();

        // Enter parent store number (retrieved from context)
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter parent store number")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter parent store number")).fill(String.valueOf(parentStoreNumber));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create")).click();

        // Fill in PFS store details (dynamic from test data)
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
        String pfsStoreName = testData.getProperty("PFSStoreName", "PFS for ") + parentStoreNumber;
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill(pfsStoreName);

        // Fill Store Number
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Number *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Number *")).fill(String.valueOf(pfsStoreNumber));
        println("[TEST] PFS Store Name: " + pfsStoreName + ", Store Number: " + pfsStoreNumber);

        // Select Region from test data
        page.getByTestId("region-combobox").locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
        String region = testData.getProperty("RegionPFS", "JS Region 02");
        page.getByText(region).click();

        // Fill Like Store from test data
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Like Store *")).click();
        String likeStore = testData.getProperty("LikeStorePFS", "7205");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Like Store *")).fill(likeStore);

        // Fill Store Open Date (using formatted date with suffix)
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
        LocalDate targetDate = LocalDate.now().plusDays(3);
        String formattedDate = Utility.prepareDateAndAdvanceIfNeeded(targetDate, page);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(formattedDate)).click();

        // Fill Address 1 from test data
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 1 *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 1 *")).fill(testData.getProperty("Address1"));

        // Fill Address 2 from test data
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 2")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Address 2")).fill(testData.getProperty("Address2"));

        // Fill City from test data
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("City *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("City *")).fill(testData.getProperty("City"));

        // Fill Postcode from test data
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Postcode *")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Postcode *")).fill(testData.getProperty("PostcodePFS", "DA11 8JH"));

        // Select Country from test data
        page.getByTestId("country-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
        String country = testData.getProperty("CountryPFS", "Northern Ireland");
        page.getByText(country).click();

        // Fill County from test data
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill(testData.getProperty("County"));

        // Submit form
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();

        // Verify creation success
        assertThat(page.getByText("Successfully created store")).isVisible();
        println("[TEST] PFS Store created successfully!");

        // Dismiss success message
        page.getByText("Successfully created storeDismiss message").click();

        // Save PFS store number to context for other tests
        TestDataContext.setStoreNumber(pfsStoreNumber);
        TestDataContext.setStoreType("PFS");
        TestDataContext.setStoreCreated(true);
        println("[TEST] PFS Store #" + pfsStoreNumber + " saved to global context");

        // Verify store details page

        page.navigate(testData.getProperty("url") + pfsStoreNumber);

        // Assertions to verify store was created correctly
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
        assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Pfs"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Parent Store Number:"))).isVisible();
        assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("ANA Number:"))).isVisible();

        println("[TEST] All PFS store verifications passed!");
    }

}

