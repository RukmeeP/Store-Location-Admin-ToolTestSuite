# Running All Tests Together - Command Reference

## Quick Start - Run All Tests

### **Recommended: Run All Tests with Clean Build**
```bash
mvn clean test
```
✅ Cleans previous builds  
✅ Compiles all classes  
✅ Runs ALL test classes (17 test files)  
✅ Generates Allure reports in `Reports/allure-results`

---

## All Available Commands

### 1. **Basic Test Execution**

#### Run all tests (without cleaning)
```bash
mvn test
```

#### Run all tests with clean build (recommended)
```bash
mvn clean test
```

#### Skip tests during build
```bash
mvn clean install -DskipTests
```

---

### 2. **Run Specific Test Classes**

#### Run single test class
```bash
mvn test -Dtest=CreateSainsburysMainStoreTest
```

#### Run multiple specific test classes
```bash
mvn test -Dtest=CreateSainsburysMainStoreTest,CreateSainsburysLocalStoreTest
```

#### Run tests matching a pattern
```bash
# Run all "Create" tests
mvn test -Dtest="Create*"

# Run all Sainsburys tests
mvn test -Dtest="CreateSainsburys*"

# Run all sub-store tests (exclude Main/Local)
mvn test -Dtest="CreateSainsburys*Store*Test" -Dtest.exclude="*Main*,*Local*"
```

---

### 3. **Run Tests by Tags**

#### Run smoke tests only
```bash
mvn test -Dgroups=smoke
```

#### Run UI tests only
```bash
mvn test -Dgroups=ui
```

#### Run multiple tag groups
```bash
mvn test -Dgroups="smoke,ui"
```

#### Exclude specific tags
```bash
mvn test -DexcludedGroups=smoke
```

---

### 4. **Run Test Suite (Ordered Execution)**

#### Run the complete test suite
```bash
mvn test -Dtest=AllStoreCreationTestsSuite
```

This runs all store creation tests in the correct order:
1. CreateSainsburysMainStoreTest
2. CreateSainsburysLocalStoreTest
3. CreateSainsburysPFSStoreTest
4. CreateSainsburysTMStoreFMviewTest
5. CreateAndEditSainsburysSpecsaversFMViewStoreTest
6. CreateSainsburysRestaurantStoreTest
7. CreateSainsburysEntertainOrderingStoreTest
8. CreateSainsburysElectricVehicleChargingStoreTest

---

### 5. **Parallel Execution (Faster)**

#### Run tests in parallel (4 threads)
```bash
mvn test -Dparallel=classes -DthreadCount=4
```

#### Adjust thread count based on your machine
```bash
# 2 threads
mvn test -Dparallel=classes -DthreadCount=2

# 8 threads
mvn test -Dparallel=classes -DthreadCount=8
```

⚠️ **Warning**: Parallel execution may cause issues with tests that share `TestDataContext`.

---

### 6. **Run with Allure Reports**

#### Run tests and generate Allure report
```bash
mvn clean test
mvn allure:serve
```

#### Generate Allure report only (after tests)
```bash
mvn allure:report
```

#### Open existing Allure report
```bash
mvn allure:serve
```

---

### 7. **Advanced Options**

#### Run tests with detailed output
```bash
mvn test -X
```

#### Run tests with less output
```bash
mvn test -q
```

#### Run tests and skip compilation if no changes
```bash
mvn test -o
```

#### Run tests with custom JVM arguments
```bash
mvn test -DargLine="-Xmx2048m -Xms512m"
```

#### Run tests in headless mode (override browser launch)
```bash
mvn test -Dheadless=true
```

---

## Test Execution Order for Dependent Tests

Since your tests use `TestDataContext` to share data between test classes, you should run them in this order:

### **Correct Order:**
1. **First**: Run Main or Local store test (creates parent store)
   ```bash
   mvn test -Dtest=CreateSainsburysMainStoreTest
   ```

2. **Then**: Run sub-store tests (use parent from TestDataContext)
   ```bash
   mvn test -Dtest="CreateSainsburysPFSStoreTest,CreateSainsburysTMStoreFMviewTest,CreateAndEditSainsburysSpecsaversFMViewStoreTest,CreateSainsburysRestaurantStoreTest,CreateSainsburysEntertainOrderingStoreTest,CreateSainsburysElectricVehicleChargingStoreTest"
   ```

### **OR: Use the Test Suite (Automatic Order)**
```bash
mvn test -Dtest=AllStoreCreationTestsSuite
```

---

## Useful Commands Summary

| Command | Description |
|---------|-------------|
| `mvn clean test` | Run all tests (recommended) |
| `mvn test -Dtest=ClassName` | Run specific test class |
| `mvn test -Dtest="Pattern*"` | Run tests matching pattern |
| `mvn test -Dgroups=smoke` | Run tests by tag |
| `mvn test -Dtest=AllStoreCreationTestsSuite` | Run ordered test suite |
| `mvn clean test && mvn allure:serve` | Run tests and view Allure report |
| `mvn test -Dparallel=classes -DthreadCount=4` | Run tests in parallel |

---

## Current Test Classes (17 total)

1. ✅ CreateSainsburysMainStoreTest
2. ✅ CreateSainsburysLocalStoreTest
3. ✅ CreateSainsburysPFSStoreTest
4. ✅ CreateSainsburysTMStoreFMviewTest
5. ✅ CreateAndEditSainsburysSpecsaversFMViewStoreTest
6. ✅ CreateSainsburysRestaurantStoreTest
7. ✅ CreateSainsburysEntertainOrderingStoreTest
8. ✅ CreateSainsburysElectricVehicleChargingStoreTest
9. ✅ LoginAndDashboardTest
10. ✅ DeleteTestCategoriesTest
11. ✅ BulkEditAddFacilityTest
12. ✅ CreateSainsburysTMStoreFMviewTest
13. ✅ EditSainsburysLocalStoreTest
14. ✅ AllStoreCreationTestsSuite (Suite)
15. Plus additional test files...

---

## Environment Variables (Optional)

You can also set environment variables for test configuration:

```bash
# Set headless mode
export HEADLESS=true
mvn test

# Set custom URL
export TEST_URL=https://your-test-environment.com
mvn test

# Set timeout
export TEST_TIMEOUT=120000
mvn test
```

---

## Troubleshooting

### Tests fail with "Parent store number not set"
**Solution**: Run Main or Local store test first:
```bash
mvn test -Dtest=CreateSainsburysMainStoreTest
```

### Tests run slowly
**Solution**: Use parallel execution:
```bash
mvn test -Dparallel=classes -DthreadCount=4
```

### Need to see detailed logs
**Solution**: Use debug mode:
```bash
mvn test -X
```

---

## Next Steps

1. **Run all tests**: `mvn clean test`
2. **View Allure report**: `mvn allure:serve`
3. **Run specific suite**: `mvn test -Dtest=AllStoreCreationTestsSuite`

Happy Testing! 🚀

