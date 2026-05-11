import org.junit.platform.suite.api.*;

/**
 * Test Suite to run all store creation tests in a specific order.
 * This ensures that parent stores are created before sub-stores that depend on them.
 *
 * Execution Order:
 * 1. Main Store (creates parent store and sets TestDataContext)
 * 2. Local Store (optional alternative parent)
 * 3. PFS Store (uses parent from TestDataContext)
 * 4. TM Store (uses parent from TestDataContext)
 * 5. Specsavers Store (uses parent from TestDataContext)
 * 6. Restaurant Store (uses parent from TestDataContext)
 * 7. Entertain Ordering Store (uses parent from TestDataContext)
 * 8. Electric Vehicle Charging Store (uses parent from TestDataContext)
 */
@Suite
@SuiteDisplayName("All Store Creation Tests Suite")
@SelectClasses({
    CreateSainsburysMainStoreTest.class,
    CreateSainsburysPFSStoreTest.class,
    CreateSainsburysTMStoreFMviewTest.class,
    CreateAndEditSainsburysSpecsaversFMViewStoreTest.class,
    CreateSainsburysRestaurantStoreTest.class,
    CreateSainsburysEntertainOrderingStoreTest.class,
    CreateSainsburysElectricVehicleChargingStoreTest.class,
        CreateSainsburysLocalStoreTest.class
})
@IncludeTags("ui")
public class AllStoreCreationTestsSuite {
    // This class is just a holder for the suite configuration
    // No implementation needed
}

