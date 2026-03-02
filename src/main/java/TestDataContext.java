/**
 * Global test data context for sharing data across multiple test classes at runtime.
 * This class acts as a centralized storage for test data that needs to be accessed
 * by different test classes in a sequential manner.
 *
 * Usage:
 *   // Store data in one test class
 *   TestDataContext.setStoreNumber(1750);
 *
 *   // Retrieve data in another test class
 *   int storeNumber = TestDataContext.getStoreNumber();
 */
public class TestDataContext {

    // Store number shared across tests
    private static int storeNumber = -1;

    // Store type (Main, Local, Express, etc.)
    private static String storeType = null;

    // Flag to track if store was created
    private static boolean storeCreated = false;

    /**
     * Set the store number in the global context
     *
     * @param number the store number to store
     */
    public static void setStoreNumber(int number) {
        storeNumber = number;
        System.out.println("[TestDataContext] Store number set to: " + number);
    }

    /**
     * Get the store number from the global context
     *
     * @return the stored store number, or -1 if not set
     */
    public static int getStoreNumber() {
        if (storeNumber == -1) {
            System.out.println("[TestDataContext] WARNING: Store number not set! Using -1.");
        }
        return storeNumber;
    }

    /**
     * Check if store number is set
     *
     * @return true if store number is set, false otherwise
     */
    public static boolean isStoreNumberSet() {
        return storeNumber != -1;
    }

    /**
     * Set the store type
     *
     * @param type the store type (e.g., "Main", "Local", "Express")
     */
    public static void setStoreType(String type) {
        storeType = type;
        System.out.println("[TestDataContext] Store type set to: " + type);
    }

    /**
     * Get the store type
     *
     * @return the stored store type, or null if not set
     */
    public static String getStoreType() {
        return storeType;
    }

    /**
     * Set flag indicating store was created
     *
     * @param created true if store was successfully created
     */
    public static void setStoreCreated(boolean created) {
        storeCreated = created;
        System.out.println("[TestDataContext] Store creation flag set to: " + created);
    }

    /**
     * Check if store was created
     *
     * @return true if store was created, false otherwise
     */
    public static boolean isStoreCreated() {
        return storeCreated;
    }

    /**
     * Get complete store information as a formatted string
     *
     * @return formatted string with all stored data
     */
    public static String getStoreInfo() {
        return String.format(
            "[Store Info] Number: %d, Type: %s, Created: %s",
            storeNumber,
            storeType != null ? storeType : "UNKNOWN",
            storeCreated ? "YES" : "NO"
        );
    }

    /**
     * Clear all test data (useful for cleanup between test suites)
     */
    public static void clear() {
        storeNumber = -1;
        storeType = null;
        storeCreated = false;
        System.out.println("[TestDataContext] All test data cleared");
    }

    /**
     * Print current test data context to console for debugging
     */
    public static void printContext() {
        System.out.println("====================================");
        System.out.println("TestDataContext Status:");
        System.out.println("  Store Number: " + (storeNumber == -1 ? "NOT SET" : storeNumber));
        System.out.println("  Store Type: " + (storeType == null ? "NOT SET" : storeType));
        System.out.println("  Store Created: " + storeCreated);
        System.out.println("====================================");
    }
}

