import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EditSainsburysLocalStoreTest {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(false));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/", new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
//            page.navigate("https://login.microsoftonline.com/b2eb8529-51f8-4d43-92bf-85201eea6023/oauth2/authorize?approval_prompt=force&client_id=cea2072e-3a22-456e-a2a0-5191d4614ff7&redirect_uri=https%3A%2F%2Flogin.slr-devel.js-devops.co.uk%2Foauth2%2Fcallback&response_type=code&scope=openid&state=7281f22ee3851953e86bcb528eed900b%3Ahttps%3A%2F%2Fadmin-v2-stg.slr-devel.js-devops.co.uk%2F&sso_reload=true");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill("Hetansh@123");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill("7216");
            page.getByText("- Test Local Store 7216").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
            page.getByTestId("storecluster-combobox").locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
            page.getByText("Corner Shops").click();
            page.getByTestId("policelist-combobox-input").click();
            page.getByText("Avon and Somerset Constabulary").click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill("44444654457");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill("56654454556");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).fill("53.223");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).fill("-2.332");
            page.getByTestId("division-combobox").locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
            page.getByTestId("division-combobox").getByText("North").click();
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Commercial Operations")).click();
            page.getByTestId("pickingType").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
            page.getByText("Picking Centre").click();
            page.getByTestId("weather-combobox-input").click();
            page.getByText("East England", new Page.GetByTextOptions().setExact(true)).click();
            page.getByTestId("delivery-combobox-input").click();
            page.getByText("Normal Priority").click();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Opening Times")).first().click();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Closed On")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Friday, 10th October")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Reopens On")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Saturday, 11th October")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Description")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Description")).fill("test");
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Exception Times")).click();
            page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^No exception times$"))).nth(4).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
            page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Saturday, 18th October")).click();
            page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
            page.getByText("Bank Holiday").click();
            page.getByTestId("OpenHour").getByLabel("").check();
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Customer Notice")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill("test call");
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Facilities")).click();
            page.getByText("assistance dogs welcome").click();
            page.locator("label").filter(new Locator.FilterOptions().setHasText("Colleague assistance available")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            assertThat(page.getByText("Successfully updated storeDismiss message")).isVisible();
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/store/SAINSBURYS/7216");
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Cluster Name: Corner"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Latitude:"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Longitude: -"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Police Force Name: Avon and"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Zone: North"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: Picking Centre"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Normal"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: East England"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
            assertThat(page.getByText("Temporary ClosuresClosed On:")).isVisible();
            assertThat(page.getByLabel("Exception Times Table")).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: test call"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Accessibility"))).isVisible();
            assertThat(page.getByText("assistance dogs welcome")).isVisible();
            assertThat(page.getByText("Colleague assistance available")).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Audit History")).click();
            assertThat(page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName("Audit History"))).isVisible();
        }
    }
}
