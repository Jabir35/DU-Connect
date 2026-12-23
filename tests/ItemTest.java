
import duconnect.model.user.*;
import duconnect.model.outlet.*;
import duconnect.model.item.*;
import duconnect.model.menu.*;
import duconnect.model.review.*;

public class ItemTest {

    public static void main(String[] args) {

        FoodItem food = new FoodItem(
                "Chicken Biryani", 120, "Rice"
        );

        ProductItem product = new ProductItem(
                "USB Drive", 500, "SanDisk", "64GB USB Drive"
        );

        // Test IDs
        System.out.println("Food ID: " + food.getId());
        System.out.println("Product ID: " + product.getId());

        // Test polymorphism
        Item[] items = {food, product};

        for (Item item : items) {
            System.out.println(item.getDetails());
        }

        // Test rating
        food.addRating(4);
        food.addRating(5);

        System.out.println("Food average rating: "
                + food.getAverageRating());

        // Test file conversion
        String foodLine = food.toFileLine();
        System.out.println("Saved food data: " + foodLine);

        FoodItem loadedFood = FoodItem.fromFileLine(foodLine);

        System.out.println("Loaded food: " + loadedFood.getDetails());
        System.out.println("Original ID: " + food.getId());
        System.out.println("Loaded ID: " + loadedFood.getId());

        // Test product file conversion
        String productLine = product.toFileLine();
        ProductItem loadedProduct = ProductItem.fromFileLine(productLine);

        System.out.println("Loaded product: "
                + loadedProduct.getDetails());

        // Test invalid price
        try {
            new FoodItem("Invalid Food", -50, "Rice");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation works: " + e.getMessage());
        }
    }
}
