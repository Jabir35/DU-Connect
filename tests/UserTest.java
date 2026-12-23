
import duconnect.model.user.*;
import duconnect.model.outlet.*;
import duconnect.model.item.*;
import duconnect.model.menu.*;
import duconnect.model.review.*;

public class UserTest {

    public static void main(String[] args) {

        Student student = new Student(
                "Jabir",
                "jabir@example.com",
                "student-hash",
                "CSE",
                "FH Hall"
        );

        Vendor vendor = new Vendor(
                "Rahim",
                "rahim@example.com",
                "vendor-hash",
                "Rahim's Food Corner",
                "01700000000"
        );

        Admin admin = new Admin(
                "Admin",
                "admin@example.com",
                "admin-hash"
        );

        // Test IDs
        System.out.println("Student ID: " + student.getId());
        System.out.println("Vendor ID: " + vendor.getId());
        System.out.println("Admin ID: " + admin.getId());

        // Test polymorphism
        User[] users = {student, vendor, admin};

        System.out.println("\n--- User Details ---");

        for (User user : users) {
            System.out.println(user.getDetails());
        }

        // Test overloaded constructors
        Student anotherStudent = new Student(
                "Karim",
                "karim@example.com",
                "another-hash"
        );

        Admin anotherAdmin = new Admin(
                "Manager",
                "manager@example.com",
                "manager-hash",
                "Content Administrator"
        );

        System.out.println("\n--- Constructor Tests ---");
        System.out.println(anotherStudent.getDetails());
        System.out.println(anotherAdmin.getDetails());

        // Test account status
        student.setActive(false);

        System.out.println("\nStudent active: " + student.isActive());

        // Test validation
        try {
            new Student("", "invalid@example.com", "some-hash");
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidation works: " + e.getMessage());
        }
    }
}
