import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;

public class CreateAndEditSainsburysSpecsaversStoreTest {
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
//          page.navigate("https://login.microsoftonline.com/b2eb8529-51f8-4d43-92bf-85201eea6023/oauth2/authorize?approval_prompt=force&client_id=cea2072e-3a22-456e-a2a0-5191d4614ff7&redirect_uri=https%3A%2F%2Flogin.slr-devel.js-devops.co.uk%2Foauth2%2Fcallback&response_type=code&scope=openid&state=bc8095288de7414e9844d9b26acee613%3Ahttps%3A%2F%2Fadmin-v2-stg.slr-devel.js-devops.co.uk%2F&sso_reload=true");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill(testData.getProperty("email"));
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill(testData.getProperty("password"));
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            page.waitForLoadState(LoadState.LOAD);
//                page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
//                page.locator("#combobox-option-SPECSAVERS");
////                page.getByText("In-store Specsavers").click();
////                page.getByText("In-store Specsavers").click();
////                page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter parent store number")).fill("7227");
//                page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter parent store number")).fill(testData.getProperty("parentStoreNumber"));
//                page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).click();
//                page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Full Store Name *")).fill("Specsavers for "+ testData.getProperty("parentStoreNumber"));
//                page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Open Date*")).click();
//                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Monday, 20th October")).click();
//                page.locator(".ds-c-box.ds-c-box--padding.contactDetailsContainer").first().click();
//                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Create Store")).click();
//                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
//                page.waitForTimeout(4000);
//                assertThat(page.getByText("Successfully created storeDismiss message")).isVisible();
//                page.waitForTimeout(10000);
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill("10616301");
            page.getByText("- Specsavers For 6301").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
                // Call editSpecsavers after navigating to the edit page
                editSpecsavers(page, testData);
        }
    }
    public static void editSpecsavers(Page page, Properties testData) {
//                    page.navigate(testData.getProperty("url")+"store/sainsburys/1061" + testData.getProperty("parentStoreNumber"), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
//                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Type: Specsavers"))).isVisible();
//                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Number :"))).isVisible();
//                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Specsavers Booking")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Specsavers Booking")).fill("www.spcsavers.com");
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill("2342984943");
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill("4252342355");
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill("riya mira");
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill("test");
                    page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits location from parent")).check();
                    page.locator("summary").filter(new Locator.FilterOptions().setHasText("Commercial Operations")).click();
                    page.getByTestId("pickingType").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
                    page.getByText("Picking Store").click();
                    page.getByTestId("delivery-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
                    page.getByText("Priority Store").click();
                    page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
                    page.getByTestId("weather-combobox").getByText("London").click();
                    page.locator("span").filter(new Locator.FilterOptions().setHasText("Opening Times")).first().click();
                    page.locator("label").filter(new Locator.FilterOptions().setHasText("Inherits Opening times from")).click();
                    page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
                    page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits closed info from")).check();
                    page.locator("summary").filter(new Locator.FilterOptions().setHasText("Exception Times")).click();
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
                    page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Thursday, 23rd October")).click();
                    page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
                    page.getByText("Boxing Day").click();
                    page.getByTestId("ClosedHour").getByLabel("").check();
                    page.locator("span").filter(new Locator.FilterOptions().setHasText("Customer Notice")).first().click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
                    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill("test call");
                    page.locator("span").filter(new Locator.FilterOptions().setHasText("Facilities")).first().click();
                    page.getByText("Adult Eye Tests").click();
                    page.locator("label").filter(new Locator.FilterOptions().setHasText("Home eye tests")).click();
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
                    page.waitForTimeout(2000);
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
                    page.waitForTimeout(4000);
                    assertThat(page.getByText("Successfully updated storeDismiss message")).isVisible();
                    page.waitForTimeout(10000);
                    page.navigate(testData.getProperty("url")+"store/sainsburys/1061" + testData.getProperty("parentStoreNumber"), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Specsavers Booking: www."))).isVisible();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: riya mira"))).isVisible();
                    page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: Picking Store"))).isVisible();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Priority"))).isVisible();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: London"))).isVisible();
                    page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
                    assertThat(page.getByLabel("Exception Times Table")).isVisible();
                    page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
                    assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: test call"))).isVisible();
                    page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
                    assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Specsavers Services"))).isVisible();
                    assertThat(page.getByText("Adult Eye Tests")).isVisible();
                    assertThat(page.getByText("Home eye tests")).isVisible();
                    page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Audit History")).click();
                    assertThat(page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName("Audit History"))).isVisible();
                }
}





