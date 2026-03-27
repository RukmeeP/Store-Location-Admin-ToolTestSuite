import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BulkEditAddFacilityTest {
    public static void main(String[] args) {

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
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill(testData.getProperty("email"));
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill(testData.getProperty("password"));
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Bulk Edits")).click();
            page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
            page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("Facilities")).locator("span").click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Numbers*")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Numbers*")).fill("7203");
            page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
            page.getByText("AccessibiliTY", new Page.GetByTextOptions().setExact(true)).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Facilities*")).click();
            page.getByText("Blue badge parking").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Bulk Edit")).click();
            page.waitForTimeout(6000);
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill("7203");
            page.getByText("- Sains Main 7203").click();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
            assertThat(page.getByText("Blue badge parking")).isVisible();

            // assertThat(page.getByLabel("Facilities")).matchesAriaSnapshot("- text: Blue badge parking");
            assertThat(page.getByLabel("Facilities")).containsText("Baskets on wheels");
            assertThat(page.getByLabel("Facilities")).containsText("Blue badge parking");

        }
    }
}