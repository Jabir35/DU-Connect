
import duconnect.model.user.*;
import duconnect.model.outlet.*;
import duconnect.model.item.*;
import duconnect.model.menu.*;
import duconnect.model.review.*;
import duconnect.service.AuthService;
import duconnect.exception.InvalidLoginException;

public class AuthTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        // Create users with placeholder password hashes
        Student student = new Student(
                "Jabir",
                "jabir@example.com",
                "student-hash",
                "CSE",
                "Salimullah Muslim Hall"
        );

        Vendor vendor = new Vendor(
                "Rahim",
                "rahim@example.com",
                "vendor-hash",
                "Rahim's Food Corner"
        );

        Admin admin = new Admin(
                "Admin",
                "admin@example.com",
                "admin-hash"
        );

        // Test registration
        System.out.println("--- Registration ---");

        authService.register(student);
        authService.register(vendor);
        authService.register(admin);

        System.out.println("Registered users: "
                + authService.getUserCount());

        // Test successful login
        System.out.println("\n--- Successful Login ---");

        try {
            User loggedInUser = authService.login(
                    "jabir@example.com",
                    "student-hash"
            );

            System.out.println("Login successful!");
            System.out.println(loggedInUser.getDetails());

        } catch (InvalidLoginException e) {
            System.out.println(e.getMessage());
        }

        // Test incorrect password
        System.out.println("\n--- Incorrect Password ---");

        try {
            authService.login(
                    "jabir@example.com",
                    "wrong-hash"
            );

        } catch (InvalidLoginException e) {
            System.out.println("Login failed: " + e.getMessage());
        }

        // Test unregistered email
        System.out.println("\n--- Unknown Email ---");

        try {
            authService.login(
                    "unknown@example.com",
                    "some-hash"
            );

        } catch (InvalidLoginException e) {
            System.out.println("Login failed: " + e.getMessage());
        }

        // Test duplicate registration
        System.out.println("\n--- Duplicate Registration ---");

        try {
            Student duplicateStudent = new Student(
                    "Another Student",
                    "jabir@example.com",
                    "another-hash"
            );

            authService.register(duplicateStudent);

        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }

        // Test inactive account
        System.out.println("\n--- Inactive Account ---");

        student.setActive(false);

        try {
            authService.login(
                    "jabir@example.com",
                    "student-hash"
            );

        } catch (InvalidLoginException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }
}
