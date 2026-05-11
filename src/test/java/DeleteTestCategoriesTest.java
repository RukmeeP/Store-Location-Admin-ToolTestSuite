//import com.microsoft.playwright.*;
//import com.microsoft.playwright.options.*;
//import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
//import java.util.*;
//import java.util.regex.Pattern;
//
//public class DeleteTestCategoriesTest {
//    public static void main(String[] args) {
//        try (Playwright playwright = Playwright.create()) {
//            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
//                    .setHeadless(false));
//            BrowserContext context = browser.newContext();
//            Page page = context.newPage();
//            page.navigate( "https://admin-v2-stg.slr-devel.js-devops.co.uk/",
//               new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
//            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
//            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
//            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
//            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill("Hetansh@123");
//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
//            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Categories")).click();
//            page.getByText("Delete").click();
//            page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
//            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Choose category *")).fill("test");
//            page.getByText("test cate three").click();
//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delete Category")).click();
//            page.getByRole(AriaRole.DIALOG).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete Category")).click();
//            assertThat(page.getByText("Category deleted")).isVisible();
//            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories");
//            // Find all category elements (update selector as needed)
//            List<Locator> categories = page.locator(".category-row").all(); // Replace .category-row with actual selector
//            boolean found = false;
//            while (true) {
//                found = false;
//                categories = page.locator(".category-row").all(); // Refresh list each iteration
//                boolean deleted = false;
//                for (Locator category : categories) {
//                    String text = category.textContent();
//                    if ((text != null && text.toLowerCase().contains("test")) || Objects.requireNonNull(text).equalsIgnoreCase(text.contains("test") ? text : "")) {
//                        found = true;
//                        category.click(); // Select the category
//                        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delete Category")).click();
//                        page.getByRole(AriaRole.DIALOG)
//                            .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete Category"))
//                            .click();
//                        assertThat(page.getByText("Category deleted")).isVisible();
//                        System.out.println("Deleted category: " + text);
//                        page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories");
//                        deleted = true;
//                        break; // Break to refresh the list after deletion
//                    }
//                }
//                if (!deleted) {
//                    break; // No more categories to delete
//                }
//            }
//            if (!found) {
//                System.out.println("✅ No categories containing 'test' found.");
//            }
//        }
//    }
//}
//
//
//


import com.microsoft.playwright.*;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * JUnit test for deleting all categories containing "test" in their name from the admin portal.
 * Steps:
 * 1. Login to the admin portal
 * 2. Delete all categories containing "test"
 */
@UsePlaywright
@DisplayName("Delete 'test' Categories from Admin Portal")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("ui")
public class DeleteTestCategoriesTest {
    private static final int NAV_TIMEOUT = 30000; // 30 seconds
    static Page page;

    /**
     * Logs into the admin portal and lands on the dashboard.
     */
    static void testLoginAndDashboard() {
        page.navigate(
                "https://admin-v2-stg.slr-devel.js-devops.co.uk/",
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
        );
        // page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/", new Page.NavigateOptions().setTimeout(NAV_TIMEOUT));
        // Wait for login textbox to be visible
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill(" rukmee.patel@jstest3.onmicrosoft.com");
//        page.waitForSelector("input[aria-label='Enter your email, phone, or']", new Page.WaitForSelectorOptions().setTimeout(NAV_TIMEOUT));
        System.out.println("Login page loaded.");
        Locator emailField = page.locator("input[type='email']");
        emailField.waitFor(new Locator.WaitForOptions().setTimeout(30000));
        emailField.fill("rukmee.patel@jstest3.onmicrosoft.com");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
        Locator passwordField = page.locator("input[type='password']");
        passwordField.waitFor(new Locator.WaitForOptions().setTimeout(30000));
        passwordField.fill("Hetansh@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
        page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/", new Page.NavigateOptions().setTimeout(NAV_TIMEOUT));
    }

    /**
     * Deletes all categories containing "test" in their name.
     */
    static void deleteTestCategories() {
//        page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories", new Page.NavigateOptions().setTimeout(NAV_TIMEOUT));
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Categories")).click();
        page.getByText("Delete").click();
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Choose category *")).click();
//        page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
        //  List<Locator> categories = page.locator(".category-row").all(); // Replace .category-row with actual selector
        boolean found = false;
        while (true) {
            Locator comboBox = page.locator("input[name='delete-category']");
            comboBox.waitFor();  // Wait for it to be available
            comboBox.click();
            comboBox.fill("test");

            // Wait for dropdown suggestions
            Locator suggestions = page.locator("ul[role='listbox'] li"); // typical ARIA listbox
            suggestions.first().waitFor();

//            int count = suggestions.count();
//            if (count == 0) {
//                System.out.println("✅ No more 'test' categories found.");
//                break;
//            }

            // Pick first suggestion
            String categoryName = suggestions.first().innerText().trim();
            suggestions.first().click();

            // Click Delete Category button
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delete Category")).click();

            // Confirm in dialog
//            Locator dialog = page.getByRole(AriaRole.DIALOG);
//            dialog.waitFor(new Locator.WaitForOptions().setTimeout(5000));
//
//            Locator deleteButton = page.locator("button:has-text(\"Delete Category\")");
//            deleteButton.waitFor(new Locator.WaitForOptions().setTimeout(5000));
//            deleteButton.click();

            page.getByRole(AriaRole.DIALOG).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete Category")).click();
//            page.waitForTimeout(15000);
            page.waitForSelector("display: flex; justify-content: center;");
//            page.locator("display: flex; justify-content: center;");

            assertThat(page.getByText("Category deleted")).isVisible();
// Allow UI to update
            page.waitForTimeout(20000);


// Check if error banner is visible
            Locator errorBanner = page.locator("text=An unknown error has occurred");
            if (errorBanner.isVisible()) {
                System.out.println("❌ Delete failed: 'An unknown error has occurred' shown in UI.");
                return; // or continue to next category
            }

// Else, wait for success
            try {
                page.getByText("Category deleted", new Page.GetByTextOptions().setExact(false))
                        .waitFor(new Locator.WaitForOptions().setTimeout(10000));
                System.out.println("🗑 Category deleted successfully.");
            } catch (PlaywrightException e) {
                System.out.println("⚠️ Deletion may have failed — no success message found.");
            }

            // Wait for success message
//            page.getByText("Category deleted").waitFor(new Locator.WaitForOptions().setTimeout(5000));
//            System.out.println("🗑 Deleted category: " + categoryName);

//            Locator successMessage = page.getByText("Category deleted", new Page.GetByTextOptions().setExact(false));
//            successMessage.waitFor(new Locator.WaitForOptions().setTimeout(100000)); // wait up to 10s
//
//            // Refresh categories page before next iteration
//            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories");
//            page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("Delete")).check();


        }

    }

    private static void waitForDeletionConfirmation() {
        page.waitForTimeout(30000);
        assertThat(page.getByText("Category deleted")).isVisible();
    }

    /**
     * Main test method to login and delete categories containing "test".
     */
    @Test
    @DisplayName("Delete all 'test' categories")
    void deleteCategory() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );
            BrowserContext context = browser.newContext();
            page = context.newPage();
            // Increase default timeout (if needed)
            page.setDefaultTimeout(60000);
            testLoginAndDashboard();
            deleteTestCategories();
            browser.close();
        }
    }
}

//        while (true) {
//            Locator testCategories = page.getByText("sdwdwdwdwdwsdwdwe21323123", new Page.GetByTextOptions().setExact(false));
//            int count = testCategories.count();
//            if (count == 0) {
//                System.out.println("✅ No more 'test' categories found.");
//                break;
//            }
//            Locator category = testCategories.first();
//            page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("Delete")).check();
//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Open menu")).click();
//            category.click();
//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delete Category")).click();
//            page.getByRole(AriaRole.DIALOG)
//                    .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete Category"))
//                    .click();
//            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/categories", new Page.NavigateOptions().setTimeout(NAV_TIMEOUT));
//        }

//    }
