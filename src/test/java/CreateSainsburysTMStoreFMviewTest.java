import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CreateSainsburysTMStoreFMviewTest {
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
//            page.navigate("https://login.microsoftonline.com/b2eb8529-51f8-4d43-92bf-85201eea6023/oauth2/authorize?approval_prompt=force&client_id=cea2072e-3a22-456e-a2a0-5191d4614ff7&redirect_uri=https%3A%2F%2Flogin.slr-devel.js-devops.co.uk%2Foauth2%2Fcallback&response_type=code&scope=openid&state=73c687108ef1dbb6e132a6915dab9960%3Ahttps%3A%2F%2Fadmin-v2-stg.slr-devel.js-devops.co.uk%2F&sso_reload=true");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill("Hetansh@123");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill(testData.getProperty("parentStoreNumber"));
            page.getByText("- Rama Beck Main").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create sub-store")).click();
            page.getByLabel("Select store type").selectOption("TM");
            page.getByLabel("Select type of substore to").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Create sub-store")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill("TM for " + testData.getProperty("parentStoreNumber"));
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Monday, 20th October")).click();
            page.locator(".ds-c-box.ds-c-box--padding.contactDetailsContainer").first().click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            page.waitForTimeout(4000);
            assertThat(page.getByText("Successfully created storeDismiss message")).isVisible();
            page.waitForTimeout(10000);
            page.navigate(testData.getProperty("url") + "store/sainsburys/1011" + testData.getProperty("parentStoreNumber"), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Travel Money"))).isVisible();
            assertThat(page.getByText("Store Status: To-be-opened")).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
        }
    }
}

