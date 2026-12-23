
import duconnect.model.item.FoodItem;
import duconnect.model.user.Student;
import duconnect.service.RatingService;
import duconnect.exception.InvalidRatingException;

public class RatingServiceTest {

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }

        System.out.println("PASSED: " + message);
    }

    public static void main(String[] args) throws InvalidRatingException {

        RatingService ratingService = new RatingService();

        Student student1 = new Student(
                "Jabir", "jabir@example.com", "hash1"
        );

        Student student2 = new Student(
                "Mahi", "mahi@example.com", "hash2"
        );

        FoodItem biryani = new FoodItem(
                "Chicken Biryani", 120.0, "Rice"
        );

        FoodItem burger = new FoodItem(
                "Burger", 100.0, "Fast Food"
        );

        // Test 1: Add the first review.
        ratingService.addReview(student1, biryani, 5);

        check(ratingService.getReviewCount() == 1,
                "First review is added");

        check(ratingService.averageFor(biryani) == 5.0,
                "Average after first review");

        // Test 2: Reject a duplicate review.
        try {
            ratingService.addReview(student1, biryani, 4);
            throw new AssertionError("Duplicate review was accepted.");
        } catch (IllegalArgumentException e) {
            check(ratingService.getReviewCount() == 1,
                    "Same student cannot review the same item twice");
        }

        // Test 3: Another student can review the same item.
        ratingService.addReview(student2, biryani, 3);

        check(ratingService.getReviewCount() == 2,
                "Different student can review the same item");

        check(ratingService.averageFor(biryani) == 4.0,
                "Average of ratings 5 and 3");

        // Test 4: Same student can review a different item.
        ratingService.addReview(student1, burger, 4);

        check(ratingService.getReviewCount() == 3,
                "Same student can review a different item");

        check(ratingService.averageFor(burger) == 4.0,
                "Average for a different item");

        // Test 5: Reject ratings outside 1–5.
        try {
            ratingService.addReview(student2, burger, 6);
            throw new AssertionError("Invalid rating was accepted.");
        } catch (InvalidRatingException e) {
            check(true, "Rating above 5 is rejected");
        }

        try {
            ratingService.addReview(student2, burger, 0);
            throw new AssertionError("Invalid rating was accepted.");
        } catch (InvalidRatingException e) {
            check(true, "Rating below 1 is rejected");
        }

        // Test 6: Item with no reviews.
        FoodItem pizza = new FoodItem(
                "Pizza", 250.0, "Fast Food"
        );

        check(ratingService.averageFor(pizza) == 0.0,
                "Item without reviews has average 0");

        // Test 7: Check the item's own rating information.
        check(biryani.getAverageRating() == 4.0,
                "Item's Rateable rating is updated");

        System.out.println("\nAll RatingService tests passed!");
    }
}
