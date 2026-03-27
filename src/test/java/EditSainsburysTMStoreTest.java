import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EditSainsburysTMStoreTest {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(false));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/store/sainsburys/10117227", new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
//
//            page.navigate("");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Edit Store")).click();
            page.getByTestId("storecluster-combobox-input").click();
            page.getByTestId("storecluster-combobox-input").click();
            page.getByText("Address 1 *Postcode *Public").click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Public Telephone")).fill("8797899988");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Private Telephone")).fill("6688988800");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).fill("tes");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("County")).press("Tab");
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Store Manager")).fill("haln mark");
            page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits location from parent")).check();
            page.getByText("Commercial Operations").click();
            page.getByTestId("weather-combobox").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
            page.getByTestId("weather-combobox").getByText("Midlands").click();
            page.getByTestId("delivery-combobox-input").click();
            page.getByText("Normal Priority").click();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Opening Times")).first().click();
            page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits Opening times from")).check();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Temporary closures")).first().click();
            page.getByRole(AriaRole.SWITCH, new Page.GetByRoleOptions().setName("Inherits closed info from")).check();
            page.getByText("Exception Times", new Page.GetByTextOptions().setExact(true)).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
            page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Friday, 10th October")).click();
            page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
            page.getByText("Boxing Day").click();
            page.getByTestId("OpenHour").getByLabel("").check();
            page.getByTestId("Remove exception time").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add a new exception time")).click();
            page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName("Open calendar")).getByTestId("Calendar-input-element").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Saturday, 11th October")).click();
            page.getByLabel("Exception Times Table").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Open menu")).click();
            page.getByText("Boxing Day").click();
            page.getByTestId("ClosedHour").getByLabel("").check();
            page.locator("span").filter(new Locator.FilterOptions().setHasText("Customer Notice")).first().click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill("twdwd");
            page.locator("summary").filter(new Locator.FilterOptions().setHasText("Facilities")).click();
            page.getByText("Travel Agents").click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Yes")).click();
            assertThat(page.getByText("Successfully updated storeDismiss message")).isVisible();
            page.navigate("https://admin-v2-stg.slr-devel.js-devops.co.uk/store/sainsburys/10117227");
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Private Telephone:"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Public Telephone:"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Commercial Operations")).click();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Delivery Priority: Normal"))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Weather Region: Midlands"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Operating Times")).click();
            assertThat(page.getByLabel("Exception Times Table")).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Customer Notice")).click();
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName("Message: twdwd"))).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Facilities")).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Services"))).isVisible();
            assertThat(page.getByText("Travel Agents")).isVisible();
            page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("Audit History")).click();
            assertThat(page.getByRole(AriaRole.TABPANEL, new Page.GetByRoleOptions().setName("Audit History"))).isVisible();
        }
    }
}
