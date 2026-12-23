
import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.item.FoodItem;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.exception.ItemSoldOutException;

import java.time.LocalDate;
import java.time.LocalTime;

public class DailyMenuEntryTest {

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }

        System.out.println("PASSED: " + message);
    }

    public static void main(String[] args) {

        // 1. Create an item and daily menu entry
        FoodItem biryani = new FoodItem("Chicken Biryani", 120.0, "Rice");

        DailyMenuEntry entry = new DailyMenuEntry(
                biryani,
                LocalDate.now(),
                "Lunch",
                10
        );

        check(entry.getPrepared() == 10, "Initial prepared quantity");
        check(entry.getLeft() == 10, "Initial remaining stock");

        // 2. Reduce stock
        try {
            entry.reduceStock(3);
            check(entry.getLeft() == 7, "Stock reduction");
        } catch (ItemSoldOutException e) {
            throw new AssertionError("Unexpected sold-out exception", e);
        }

        // 3. Try reducing more stock than available
        try {
            entry.reduceStock(8);
            throw new AssertionError("Expected ItemSoldOutException");
        } catch (ItemSoldOutException e) {
            check(entry.getLeft() == 7, "Insufficient stock does not change quantity");
        }

        // 4. Reject invalid quantity
        try {
            entry.reduceStock(0);
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check(true, "Zero quantity is rejected");
        } catch (ItemSoldOutException e) {
            throw new AssertionError("Unexpected exception", e);
        }

        // 5. Mark the entry as sold out
        entry.markSoldOut();

        check(entry.getLeft() == 0, "Mark sold out sets stock to zero");
        check(entry.isSoldOut(), "Sold-out status");

        // 6. Test Outlet ownership
        Outlet outlet = new Outlet(
                "Curzon Hall Canteen",
                "Curzon Hall",
                LocalTime.of(8, 0),
                LocalTime.of(20, 0)
        ) {
            @Override
            public boolean isOpenNow() {
                return isWithinOperatingHours(LocalTime.now());
            }

            @Override
            public String getLocationInfo() {
                return getLocation();
            }
        };

        outlet.addItem(biryani);

        DailyMenuEntry lunchEntry = new DailyMenuEntry(
                biryani,
                LocalDate.now(),
                "Lunch",
                50
        );

        outlet.addDailyMenuEntry(lunchEntry);

        check(outlet.getItems().size() == 1, "Outlet stores its item");
        check(outlet.getDailyMenuEntries().size() == 1,
                "Outlet stores its daily menu entry");

        // 7. Reject an entry whose item does not belong to the outlet
        FoodItem burger = new FoodItem("Burger", 100.0, "Fast Food");

        DailyMenuEntry burgerEntry = new DailyMenuEntry(
                burger,
                LocalDate.now(),
                "Evening",
                20
        );

        try {
            outlet.addDailyMenuEntry(burgerEntry);
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check(true, "Outlet rejects entries for unregistered items");
        }

        // 8. Check that the returned item list cannot be modified externally
        try {
            outlet.getItems().add(burger);
            throw new AssertionError("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            check(true, "Outlet item list cannot be modified externally");
        }

        System.out.println("\nAll DailyMenuEntry tests passed!");
    }
}
