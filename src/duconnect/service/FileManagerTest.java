
package duconnect.service;

import duconnect.model.Admin;
import duconnect.model.Student;
import duconnect.model.User;
import duconnect.model.Vendor;

import java.io.IOException;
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
