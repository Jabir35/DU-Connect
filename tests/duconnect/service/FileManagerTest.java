
package duconnect.service;

import duconnect.model.user.Admin;
import duconnect.model.outlet.CampusCafe;
import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.outlet.FoodCart;
import duconnect.model.item.FoodItem;
import duconnect.model.outlet.HallCanteen;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.model.item.ProductItem;
import duconnect.model.item.Rateable;
import duconnect.model.review.Review;
import duconnect.model.user.Student;
import duconnect.model.user.User;
import duconnect.model.user.Vendor;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class FileManagerTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        Path testDirectory = null;

        try {
            testDirectory = Files.createTempDirectory(
                    "duconnect-file-test"
            );

            FileManager fileManager =
                    new FileManager(testDirectory.toString());

            System.out.println("Starting FileManager tests...\n");

            testReadWriteLines(fileManager);

            testMissingFile(fileManager);

            testSaveAndLoadUsers(fileManager);

            testSkipCorruptedLines(fileManager);

            testSaveAndLoadDomainData(fileManager);

        } catch (Exception e) {
            System.out.println("TEST SETUP ERROR: " + e.getMessage());
            failed++;

        } finally {
            if (testDirectory != null) {
                try {
                    deleteDirectory(testDirectory);
                } catch (IOException e) {
                    System.out.println(
                            "Could not delete temporary test directory: "
                                    + e.getMessage()
                    );
                }
            }
        }

        System.out.println("\n==============================");
        System.out.println("FileManager Test Results");
        System.out.println("==============================");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("==============================");

        if (failed == 0) {
            System.out.println("ALL TESTS PASSED!");
        } else {
            System.out.println("SOME TESTS FAILED!");
        }
    }

    private static void testSaveAndLoadDomainData(FileManager fileManager)
            throws Exception {
        Outlet hall = new HallCanteen(
                "Hall Canteen", "Hall location",
                LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Sample Hall", "Ground Floor"
        );
        Outlet cart = new FoodCart(
                "Tea Cart", "TSC", LocalTime.of(9, 0),
                LocalTime.of(21, 0), "TSC", "C-10"
        );
        Outlet cafe = new CampusCafe(
                "Campus Cafe", "Curzon area", LocalTime.of(9, 0),
                LocalTime.of(19, 0), "Curzon Hall", "First Floor"
        );
        List<Outlet> originalOutlets = Arrays.asList(hall, cart, cafe);

        FoodItem food = new FoodItem("Chicken|Biryani", 140,
                "Lunch|Special");
        ProductItem product = new ProductItem("Travel Mug", 300,
                "DU Shop", "Steel|insulated mug");
        hall.addItem(food);
        cafe.addItem(product);

        DailyMenuEntry entry = new DailyMenuEntry(
                food, LocalDate.of(2026, 12, 23), "Lunch|Special", 12
        );
        entry.updateStock(4);
        hall.addDailyMenuEntry(entry);

        Student student = new Student(
                "Test Student", "persistence.student@example.com", "hash"
        );
        Review review = new Review(student, food, 5);

        fileManager.saveOutlets(originalOutlets);
        fileManager.saveItems(originalOutlets);
        fileManager.saveDailyMenuEntries(originalOutlets);
        fileManager.saveReviews(List.of(review));

        List<Outlet> loadedOutlets = fileManager.loadOutlets();
        List<Item> loadedItems = fileManager.loadItems(loadedOutlets);
        List<DailyMenuEntry> loadedEntries =
                fileManager.loadDailyMenuEntries(loadedOutlets);
        List<Review> loadedReviews = fileManager.loadReviews(
                List.of(student), loadedOutlets
        );

        check("Restore all outlet subtypes", loadedOutlets.size() == 3
                && loadedOutlets.get(0) instanceof HallCanteen
                && loadedOutlets.get(1) instanceof FoodCart
                && loadedOutlets.get(2) instanceof CampusCafe);
        check("Preserve outlet IDs", loadedOutlets.get(0).getId()
                == hall.getId());
        check("Restore items and outlet relationships", loadedItems.size() == 2
                && loadedOutlets.get(0).getItems().size() == 1
                && loadedOutlets.get(2).getItems().size() == 1);
        check("Preserve item fields containing pipes",
                loadedItems.get(0).getName().equals("Chicken|Biryani"));
        check("Restore daily menu entry and remaining stock",
                loadedEntries.size() == 1
                        && loadedEntries.get(0).getLeft() == 4
                        && loadedEntries.get(0).getSlot()
                        .equals("Lunch|Special"));
        check("Restore review and item rating aggregate",
                loadedReviews.size() == 1
                        && loadedReviews.get(0).getRating() == 5
                        && ((Rateable) loadedItems.get(0))
                        .getAverageRating() == 5.0);
    }

    // Test writing and reading lines
    private static void testReadWriteLines(
            FileManager fileManager) throws IOException {

        List<String> originalLines = Arrays.asList(
                "First line",
                "Second line",
                "Third line"
        );

        fileManager.writeLines("test.txt", originalLines);

        List<String> loadedLines =
                fileManager.readLines("test.txt");

        check(
                "Read and write lines",
                originalLines.equals(loadedLines)
        );
    }

    // Test behavior when a file does not exist
    private static void testMissingFile(
            FileManager fileManager) throws IOException {

        List<String> lines =
                fileManager.readLines("missing.txt");

        check(
                "Missing file returns empty list",
                lines.isEmpty()
        );
    }

    // Test saving and loading all user types
    private static void testSaveAndLoadUsers(
            FileManager fileManager) throws IOException {

        Student student = new Student(
                "Rahim",
                "rahim@example.com",
                "hash123",
                "Computer Science",
                "Salimullah Hall"
        );

        student.setActive(false);

        Vendor vendor = new Vendor(
                "Karim",
                "karim@example.com",
                "hash456",
                "Karim's Tea Stall",
                "01700000000"
        );

        Admin admin = new Admin(
                "Jamal",
                "jamal@example.com",
                "hash789",
                "System Administrator"
        );

        List<User> originalUsers = Arrays.asList(
                student,
                vendor,
                admin
        );

        fileManager.saveUsers(originalUsers);

        List<User> loadedUsers =
                fileManager.loadUsers();

        check(
                "Save and load user count",
                loadedUsers.size() == 3
        );

        if (loadedUsers.size() != 3) {
            return;
        }

        User loadedStudent = loadedUsers.get(0);
        User loadedVendor = loadedUsers.get(1);
        User loadedAdmin = loadedUsers.get(2);

        // Check user types
        check(
                "Restore Student object",
                loadedStudent instanceof Student
        );

        check(
                "Restore Vendor object",
                loadedVendor instanceof Vendor
        );

        check(
                "Restore Admin object",
                loadedAdmin instanceof Admin
        );

        // Check IDs
        check(
                "Preserve Student ID",
                loadedStudent.getId() == student.getId()
        );

        check(
                "Preserve Vendor ID",
                loadedVendor.getId() == vendor.getId()
        );

        check(
                "Preserve Admin ID",
                loadedAdmin.getId() == admin.getId()
        );

        // Check common user information
        check(
                "Preserve user name",
                loadedStudent.getName().equals("Rahim")
        );

        check(
                "Preserve user email",
                loadedVendor.getEmail().equals("karim@example.com")
        );

        check(
                "Preserve password hash",
                loadedAdmin.getPasswordHash().equals("hash789")
        );

        // Check active status
        check(
                "Preserve inactive status",
                !loadedStudent.isActive()
        );

        check(
                "Preserve active status",
                loadedVendor.isActive()
        );

        // Check Student-specific information
        Student restoredStudent = (Student) loadedStudent;

        check(
                "Preserve Student department",
                restoredStudent.getDepartment()
                        .equals("Computer Science")
        );

        check(
                "Preserve Student hall",
                restoredStudent.getHallName()
                        .equals("Salimullah Hall")
        );

        // Check Vendor-specific information
        Vendor restoredVendor = (Vendor) loadedVendor;

        check(
                "Preserve Vendor shop name",
                restoredVendor.getShopName()
                        .equals("Karim's Tea Stall")
        );

        check(
                "Preserve Vendor contact number",
                restoredVendor.getContactNumber()
                        .equals("01700000000")
        );

        // Check Admin-specific information
        Admin restoredAdmin = (Admin) loadedAdmin;

        check(
                "Preserve Admin designation",
                restoredAdmin.getDesignation()
                        .equals("System Administrator")
        );
    }

    // Test that corrupted records do not stop loading
    private static void testSkipCorruptedLines(
            FileManager fileManager) throws IOException {

        Student student = new Student(
                "Hasan",
                "hasan@example.com",
                "hash111",
                "CSE",
                "Fazlul Huq Hall"
        );

        Vendor vendor = new Vendor(
                "Rafi",
                "rafi@example.com",
                "hash222",
                "Rafi's Store",
                "01800000000"
        );

        List<User> users = Arrays.asList(student, vendor);

        fileManager.saveUsers(users);

        // Read the valid records
        List<String> lines =
                new ArrayList<>(
                        fileManager.readLines("users.txt")
                );

        // Insert a corrupted record between valid records
        lines.add(1, "THIS_IS_A_CORRUPTED_RECORD");

        fileManager.writeLines("users.txt", lines);

        // Load should skip the corrupted record
        List<User> loadedUsers =
                fileManager.loadUsers();

        check(
                "Skip corrupted record and load valid users",
                loadedUsers.size() == 2
        );

        if (loadedUsers.size() == 2) {
            check(
                    "First valid user loaded",
                    loadedUsers.get(0).getEmail()
                            .equals("hasan@example.com")
            );

            check(
                    "User after corrupted record loaded",
                    loadedUsers.get(1).getEmail()
                            .equals("rafi@example.com")
            );
        }
    }

    // Simple assertion helper
    private static void check(String testName, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }

    // Delete temporary test files and directory
    private static void deleteDirectory(Path directory)
            throws IOException {

        try (var paths = Files.walk(directory)) {

            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }
    }
}
