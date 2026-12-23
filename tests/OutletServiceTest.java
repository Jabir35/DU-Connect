import duconnect.exception.DuplicateOutletException;
import duconnect.exception.UnauthorizedActionException;
import duconnect.model.user.Admin;
import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.item.FoodItem;
import duconnect.model.outlet.HallCanteen;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.model.user.Student;
import duconnect.model.user.Vendor;
import duconnect.service.OutletService;

import java.time.LocalDate;
import java.time.LocalTime;

public class OutletServiceTest {

    private static int passed;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        passed++;
        System.out.println("PASSED: " + message);
    }

    public static void main(String[] args) throws Exception {
        OutletService service = new OutletService();
        Vendor owner = new Vendor(
                "Owner", "owner@example.com", "hash", "Owner Foods"
        );
        Vendor otherVendor = new Vendor(
                "Other", "other@example.com", "hash", "Other Foods"
        );
        Admin admin = new Admin("Admin", "admin@example.com", "hash");
        Student student = new Student(
                "Student", "student@example.com", "hash"
        );
        Outlet outlet = hall("Owner Hall Canteen", "Owner Hall");
        Outlet otherOutlet = hall("Other Hall Canteen", "Other Hall");

        service.addOutlet(owner, outlet);
        service.addOutlet(otherVendor, otherOutlet);
        check(service.getOutlets().size() == 2,
                "Vendor can register and own an outlet");

        try {
            service.addOutlet(owner, outlet);
            throw new AssertionError("Expected duplicate outlet rejection");
        } catch (DuplicateOutletException expected) {
            check(true, "Duplicate outlet registration is rejected");
        }

        Item item = new FoodItem("Chicken Biryani", 120, "Lunch");
        service.addItem(owner, outlet, item);
        check(outlet.getItems().contains(item),
                "Owner can add an item to their outlet");

        try {
            service.addItem(otherVendor, outlet,
                    new FoodItem("Unauthorized Item", 50, "Snack"));
            throw new AssertionError("Expected owner check to reject vendor");
        } catch (UnauthorizedActionException expected) {
            check(outlet.getItems().size() == 1,
                    "Another vendor cannot add items to this outlet");
        }

        try {
            service.addItem(student, outlet,
                    new FoodItem("Student Item", 40, "Snack"));
            throw new AssertionError("Expected role check to reject student");
        } catch (UnauthorizedActionException expected) {
            check(outlet.getItems().size() == 1,
                    "Student cannot manage an outlet");
        }

        DailyMenuEntry entry = new DailyMenuEntry(
                item, LocalDate.now(), "Lunch", 10
        );
        service.postDailyMenu(owner, outlet, entry);
        check(outlet.getDailyMenuEntries().contains(entry),
                "Owner can post a menu entry for an outlet item");

        try {
            service.postDailyMenu(otherVendor, outlet, entry);
            throw new AssertionError("Expected owner check to reject vendor");
        } catch (UnauthorizedActionException expected) {
            check(outlet.getDailyMenuEntries().size() == 1,
                    "Another vendor cannot post to this outlet");
        }

        service.updateStock(owner, outlet, entry, 4);
        check(entry.getLeft() == 4, "Owner can set remaining stock");

        service.updateStock(admin, outlet, entry, 7);
        check(entry.getLeft() == 7, "Admin can update any outlet's stock");

        try {
            service.updateStock(owner, outlet, entry, 11);
            throw new AssertionError("Expected invalid stock rejection");
        } catch (IllegalArgumentException expected) {
            check(entry.getLeft() == 7,
                    "Stock cannot exceed the prepared quantity");
        }

        try {
            service.markSoldOut(otherVendor, outlet, entry);
            throw new AssertionError("Expected owner check to reject vendor");
        } catch (UnauthorizedActionException expected) {
            check(entry.getLeft() == 7,
                    "Another vendor cannot change stock");
        }

        service.markSoldOut(owner, outlet, entry);
        check(entry.isSoldOut(), "Owner can mark an item sold out");

        Outlet adminOutlet = hall("Admin Hall Canteen", "Admin Hall");
        service.addOutlet(admin, adminOutlet);
        Item adminItem = new FoodItem("Tea", 20, "Drink");
        service.addItem(admin, adminOutlet, adminItem);
        check(adminOutlet.getItems().contains(adminItem),
                "Admin can register and manage an outlet");

        System.out.println("\nAll OutletService tests passed: "
                + passed + " checks.");
    }

    private static Outlet hall(String name, String hallName) {
        return new HallCanteen(
                name, hallName, LocalTime.of(8, 0), LocalTime.of(20, 0),
                hallName, "Ground Floor"
        );
    }
}
