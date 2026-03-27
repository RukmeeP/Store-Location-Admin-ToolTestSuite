import com.microsoft.playwright.*;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;

@UsePlaywright
public class DeleteTestCategories {
    static Page page;

    static void testLoginAndDashboard() {
        page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions()
                .setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions()
                .setName("Enter the password for rukmee")).fill("Hetansh@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();

        // Land on dashboard
        page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/");
    }

    static void deleteTestCategories() {
        page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories");

        while (true) {
            // Find categories with "test" in name
            Locator testCategories = page.getByText("test", new Page.GetByTextOptions().setExact(false));

            int count = testCategories.count();
            if (count == 0) {
                System.out.println("✅ No more 'test' categories found.");
                break;
            }

            // Take first "test" category
            Locator category = testCategories.first();

            // Perform delete steps
            page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("Delete")).check();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Open menu")).click();
            category.click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delete Category")).click();
            page.getByRole(AriaRole.DIALOG)
                    .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete Category"))
                    .click();

            // Refresh to avoid stale locators
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories");
        }
    }

    @Test
    public void DeleteCategory() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );
            BrowserContext context = browser.newContext();
            page = context.newPage();

            // Step 1: Login
            testLoginAndDashboard();

            // Step 2: Delete all categories containing "test"
            deleteTestCategories();

            browser.close();
        }
    }
}
