
import duconnect.model.*;

import java.time.LocalTime;

public class OutletTest {

    public static void main(String[] args) {

        HallCanteen hallCanteen = new HallCanteen(
                "Salimullah Hall Canteen",
                "University of Dhaka",
                LocalTime.of(8, 0),
                LocalTime.of(21, 0),
                "Salimullah Muslim Hall",
                "Ground Floor"
        );

        FoodCart foodCart = new FoodCart(
                "Fuchka Corner",
                "TSC Area",
                LocalTime.of(14, 0),
                LocalTime.of(22, 0),
                "Near TSC",
                "FC-01"
        );

        CampusCafe campusCafe = new CampusCafe(
                "DU Cafe",
                "Curzon Hall Area",
                LocalTime.of(9, 0),
                LocalTime.of(20, 0),
                "Arts Building",
                "First Floor"
        );

        StudentSeller studentSeller = new StudentSeller(
                "Student Gadget Shop",
                "Business Faculty Area",
                LocalTime.of(10, 0),
                LocalTime.of(18, 0),
                "Rahim",
                "CSE"
        );

        // Test IDs
        System.out.println("Hall Canteen ID: " + hallCanteen.getId());
        System.out.println("Food Cart ID: " + foodCart.getId());
        System.out.println("Campus Cafe ID: " + campusCafe.getId());
        System.out.println("Student Seller ID: " + studentSeller.getId());

        // Test polymorphism
        Outlet[] outlets = {
                hallCanteen,
                foodCart,
                campusCafe,
                studentSeller
        };

        System.out.println("\n--- Outlet Details ---");

        for (Outlet outlet : outlets) {
            System.out.println(outlet.getDetails());
        }

        // Test active status
        foodCart.setActive(false);

        System.out.println("\nFood cart open: " + foodCart.isOpenNow());

        // Test location information
        System.out.println("\n--- Location Information ---");

        for (Outlet outlet : outlets) {
            System.out.println(outlet.getLocationInfo());
        }

        // Test invalid operating hours
        try {
            new HallCanteen(
                    "Test Canteen",
                    "DU",
                    LocalTime.of(8, 0),
                    LocalTime.of(8, 0),
                    "Test Hall",
                    "Ground Floor"
            );
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidation works: " + e.getMessage());
        }
    }
}
