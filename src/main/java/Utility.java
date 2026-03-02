import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class Utility
{
public static int getRandomFourDigitNumber() {
    Random rand = new Random();
    //getRandomFourDigitNumber(1551, 1999, excludeList);
    List<Integer> excludeList = Arrays.asList(1589, 1610, 1625, 1644, 1655, 1670, 1696, 1717, 1718, 1800, 1801, 1802, 1835, 1845, 1848, 1850, 1919, 1997);
    int storeNumber;
  int  min = 1551;
   int max = 1999;
    do {
        storeNumber = rand.nextInt((max - min) + 1) + min;
    } while (excludeList.contains(storeNumber));
    return storeNumber;

}
    public static String formatDateWithSuffix(LocalDate date) {
        int day = date.getDayOfMonth();
        String suffix;
        if (day >= 11 && day <= 13) {
            suffix = "th";
        } else {
            switch (day % 10) {
                case 1: suffix = "st"; break;
                case 2: suffix = "nd"; break;
                case 3: suffix = "rd"; break;
                default: suffix = "th";
            }
        }
        // Build the formatted string directly to avoid regex issues
        // Format: "DayOfWeek, dayth MonthName" e.g., "Saturday, 7th March"
        String dayOfWeek = date.format(DateTimeFormatter.ofPattern("EEEE"));
        String monthName = date.format(DateTimeFormatter.ofPattern("MMMM"));

        return dayOfWeek + ", " + day + suffix + " " + monthName;
    }
    public static String prepareDateAndAdvanceIfNeeded(LocalDate targetDate, Page page) {
        String formattedDate = Utility.formatDateWithSuffix(targetDate);
        LocalDate now = LocalDate.now();
        if (targetDate.getYear() != now.getYear() || targetDate.getMonth() != now.getMonth()) {
            if (targetDate.getYear() != now.getYear()) {
                formattedDate += " " + targetDate.getYear();
            }
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next Month")).click();
        }
        return formattedDate;
    }
}
    // In your test:
