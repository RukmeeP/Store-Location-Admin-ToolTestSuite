import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EditSainsburysPFSStoreTest {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(false));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/", new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
//            page.navigate("https://login.microsoftonline.com/b2eb8529-51f8-4d43-92bf-85201eea6023/oauth2/authorize?approval_prompt=force&client_id=cea2072e-3a22-456e-a2a0-5191d4614ff7&redirect_uri=https%3A%2F%2Flogin.slr-devel.js-devops.co.uk%2Foauth2%2Fcallback&response_type=code&scope=openid&state=c94f3613b622a7fd87487d5f2f0dff6c%3Ahttps%3A%2F%2Fadmin-v2-stg.slr-devel.js-devops.co.uk%2F&sso_reload=true");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter your email, phone, or")).fill("rukmee.patel@jstest3.onmicrosoft.com");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter the password for rukmee")).fill("Hetansh@123");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).click();
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill("72127");
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).press("ArrowDown");
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).press("ArrowLeft");
            page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("store search")).fill("7217");
            page.getByText("- Pfs For 7227").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
            page.getByTestId("storecluster-combobox-input").click();
            page.getByText("Co-located PFS").click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill("4223343443");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill("4425436645");
            page.getByTestId("policelist-combobox-input").click();
            page.getByText("Avon and Somerset Constabulary").click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill("helen sam");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Latitude")).fill("53.221");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Longitude")).fill("-2.334");
            page.getByTestId("division-combobox-input").click();
            page.getByTestId("division-combobox").getByText("South").click();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Commercial Operations")).first().click();
            page.getByTestId("pickingType").locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Open menu$"))).click();
            page.getByText("Picking Centre").click();
            page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
            page.getByText("Midlands").click();
            page.getByTestId("delivery-combobox-input").click();
            page.getByText("Showcase Priority").click();
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Opening Times")).click();
            page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits Opening times from")).check();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
            page.locator("label").filter(new Locator.FilterOptions().setHasText("Inherits closed info from")).click();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Exception Times")).first().click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
            page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sunday, 12th October")).click();
            page.getByPlaceholder("Select", new Page.GetByPlaceholderOptions().setExact(true)).click();
            page.getByText("Bank Holiday").click();
            page.getByTestId("OpenHour").getByLabel("").check();
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Customer Notice")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill("rteff");
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Facilities")).click();
            page.getByText("Diesel").click();
            page.getByText("Petrol", new Page.GetByTextOptions().setExact(true)).click();
            page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("Car Wash").setExact(true)).check();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            assertThat(page.getByText("Successfully updated storeDismiss message")).isVisible();
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/store/SAINSBURYS/7217");
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Cluster Name: Co-"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Police Force Name: Avon and"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Store Manager: helen sam"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Longitude: -"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Latitude:"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Zone: South"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Picking Type: Picking Centre"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: Midlands"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Showcase"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
            assertThat(page.getByLabel("Exception Times Table")).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: rteff"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Petrol station"))).isVisible();
            assertThat(page.getByText("Car Wash")).isVisible();
            assertThat(page.getByText("Diesel")).isVisible();
            assertThat(page.getByText("Petrol", new Page.GetByTextOptions().setExact(true))).isVisible();
            assertThat(page.getByText("Petrol", new Page.GetByTextOptions().setExact(true))).isVisible();
            assertThat(page.getByText("Diesel")).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Audit History")).click();
            assertThat(page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName("Audit History"))).isVisible();
        }
    }
}

