import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import org.junit.jupiter.api.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;


/**
 * JUnit test for login and dashboard validation using Playwright.
 * Automates login and verifies dashboard elements for the admin portal.
 */
@DisplayName("Admin Portal Login and Dashboard Test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("ui")
//@Disabled

public final class LoginAndDashboardTest {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private LoginAndDashboardTest() {
    }

    /**
     * Test login and dashboard visibility.
     */


    public static void loginAndVerify(Page page) {
        Properties testData = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/test-data.properties")) {
            testData.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test data", e);
        }
        page.navigate(testData.getProperty("url"), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill("Hetansh@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        assertThat(page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Select Your Branddismiss$"))).first()).isVisible();
        assertThat(page.getByText("Store Locations Admin").nth(1)).isVisible();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Categories"))).isVisible();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Facilities"))).isVisible();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Bulk Edits"))).isVisible();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Export Data"))).isVisible();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Welcome to the Store Locations Admin Tool!"))).isVisible();

        // assertions
        assertThat(page.locator("div")
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Select Your Branddismiss$"))).first()).isVisible();
        assertThat(page.getByText("Store Locations Admin").nth(1)).isVisible();
    }

    /**
     * Setup Playwright and browser before each test.
     */
    @BeforeEach
    void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        context = browser.newContext();
        page = context.newPage();
    }

    /**
     * Close browser and Playwright after each test.
     */
    @AfterEach
    void tearDown() {
        context.close();
        browser.close();
        playwright.close();
    }


    // reusable method to login and verify dashboard elements

    /**
     * Test login and dashboard visibility.
     */
    @Test
    @DisplayName("Should login and display dashboard elements")
    @Tag("smoke")
    void testLoginAndDashboard() {
        Properties testData = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/test-data.properties")) {
            testData.load(fis);
        } catch (IOException e) {
            System.err.println("Failed to load test data: " + e.getMessage());
            return;
        }
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(false));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();
            page.navigate(testData.getProperty("url"), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill("Hetansh@123");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            assertThat(page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Select Your Branddismiss$"))).first()).isVisible();
            assertThat(page.getByText("Store Locations Admin").nth(1)).isVisible();
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Categories"))).isVisible();
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Facilities"))).isVisible();
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Bulk Edits"))).isVisible();
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Export Data"))).isVisible();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Welcome to the Store Locations Admin Tool!"))).isVisible();
        }
    }

}