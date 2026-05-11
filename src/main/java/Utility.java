import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Utility {
    private static final int INITIAL_STORE_NUMBER = 9600;
    private static final int MAX_FOUR_DIGIT_STORE_NUMBER = 9999;
    private static final java.nio.file.Path STORE_NUMBER_SEQUENCE_FILE = java.nio.file.Path.of("src", "test", "resources", "store-number-sequence.txt");

    public static synchronized int getRandomFourDigitNumber() {
        int lastUsedStoreNumber = readLastUsedStoreNumber();
        int nextStoreNumber = lastUsedStoreNumber + 1;

        if (nextStoreNumber > MAX_FOUR_DIGIT_STORE_NUMBER) {
            throw new IllegalStateException(
                    "No unused 4-digit store numbers remain in the configured sequence. "
                            + "Last issued store number was " + lastUsedStoreNumber + "."
            );
        }

        writeLastUsedStoreNumber(nextStoreNumber);
        return nextStoreNumber;
    }


    private static int readLastUsedStoreNumber() {
        try {
            if (Files.notExists(STORE_NUMBER_SEQUENCE_FILE)) {
                return INITIAL_STORE_NUMBER;
            }

            String storedValue = Files.readString(STORE_NUMBER_SEQUENCE_FILE).trim();
            if (storedValue.isEmpty()) {
                return INITIAL_STORE_NUMBER;
            }

            int parsedValue = Integer.parseInt(storedValue);
            if (parsedValue < INITIAL_STORE_NUMBER || parsedValue > MAX_FOUR_DIGIT_STORE_NUMBER) {
                throw new IllegalStateException(
                        "Stored store number sequence value is out of range: " + parsedValue
                );
            }

            return parsedValue;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read the store number sequence file.", e);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Store number sequence file contains an invalid number.", e);
        }
    }

    private static void writeLastUsedStoreNumber(int storeNumber) {
        try {
            Files.createDirectories(STORE_NUMBER_SEQUENCE_FILE.getParent());
            Files.writeString(STORE_NUMBER_SEQUENCE_FILE, String.valueOf(storeNumber));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to persist the next store number.", e);
        }
    }

    public static String formatDateWithSuffix(LocalDate date) {
        int day = date.getDayOfMonth();
        String suffix;
        if (day >= 11 && day <= 13) {
            suffix = "th";
        } else {
            suffix = switch (day % 10) {
                case 1 -> "st";
                case 2 -> "nd";
                case 3 -> "rd";
                default -> "th";
            };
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
