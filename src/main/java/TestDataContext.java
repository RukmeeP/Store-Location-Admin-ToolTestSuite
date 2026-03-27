// java
     import java.io.*;
     import java.util.Properties;

     public class TestDataContext {
         private static int storeNumber = -1;
         private static String storeType = "";
         private static boolean storeCreated = false;
         private static final String CONTEXT_FILE = "target/test-context.properties";

         static {
             loadFromFile();
         }

         public static void setStoreNumber(int number) {
             storeNumber = number;
             saveToFile();
         }

         public static int getStoreNumber() {
             return storeNumber;
         }

         public static void setStoreType(String type) {
             storeType = type;
             saveToFile();
         }

         public static String getStoreType() {
             return storeType;
         }

         public static void setStoreCreated(boolean created) {
             storeCreated = created;
             saveToFile();
         }

         public static boolean isStoreCreated() {
             return storeCreated;
         }

         public static boolean isStoreNumberSet() {
             return storeNumber > 0;
         }

         public static void printContext() {
             System.out.println("[TestDataContext] Store Number: " + storeNumber +
                              ", Store Type: " + storeType +
                              ", Store Created: " + storeCreated);
         }

         public static void clearContext() {
             storeNumber = -1;
             storeType = "";
             storeCreated = false;
             deleteContextFile();
         }

         private static void saveToFile() {
             try {
                 Properties props = new Properties();
                 props.setProperty("storeNumber", String.valueOf(storeNumber));
                 props.setProperty("storeType", storeType);
                 props.setProperty("storeCreated", String.valueOf(storeCreated));

                 try (FileOutputStream fos = new FileOutputStream(CONTEXT_FILE)) {
                     props.store(fos, "Test Data Context");
                 }
             } catch (IOException e) {
                 System.err.println("[TestDataContext] Failed to save context: " + e.getMessage());
             }
         }

         private static void loadFromFile() {
             try (FileInputStream fis = new FileInputStream(CONTEXT_FILE)) {
                 Properties props = new Properties();
                 props.load(fis);

                 String storeNumStr = props.getProperty("storeNumber", "-1");
                 storeNumber = Integer.parseInt(storeNumStr);
                 storeType = props.getProperty("storeType", "");
                 storeCreated = Boolean.parseBoolean(props.getProperty("storeCreated", "false"));

                 System.out.println("[TestDataContext] Loaded context from file: Store #" + storeNumber);
             } catch (IOException e) {
                 System.out.println("[TestDataContext] No previous context file found, starting fresh");
             }
         }

         private static void deleteContextFile() {
             File file = new File(CONTEXT_FILE);
             if (file.exists()) {
                 file.delete();
             }
         }
     }