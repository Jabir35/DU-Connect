import duconnect.model.item.FoodItem;

public class FoodItemTest {

    public static void main(String[] args) {

        // Test 1: Create a food item
        FoodItem item = new FoodItem("Chicken Biryani", 150, "Rice");

        System.out.println("Original item:");
        System.out.println(item);

        // Test 2: Convert object into a file line
        String data = item.toFileLine();

        System.out.println("\nFile representation:");
        System.out.println(data);

        // Test 3: Reconstruct object from file line
        FoodItem loadedItem = FoodItem.fromFileLine(data);

        System.out.println("\nReconstructed item:");
        System.out.println(loadedItem);

        // Test 4: Update price
        loadedItem.setPrice(180);

        System.out.println("\nAfter price update:");
        System.out.println(loadedItem);

        // Test 5: Invalid price
        try {
            loadedItem.setPrice(-50);
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidation test:");
            System.out.println(e.getMessage());
        }
    }
}