import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.outlet.FoodCart;
import duconnect.model.item.FoodItem;
import duconnect.model.outlet.HallCanteen;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.service.SearchService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public class SearchServiceTest {

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }

        System.out.println("PASSED: " + message);
    }

    public static void main(String[] args) {
        HallCanteen salimullah = new HallCanteen(
                "Salimullah Canteen", "Salimullah Muslim Hall",
                LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Salimullah Muslim Hall", "Ground Floor"
        );
        HallCanteen jagannath = new HallCanteen(
                "Jagannath Canteen", "Jagannath Hall",
                LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Jagannath Hall", "Ground Floor"
        );
        FoodCart cart = new FoodCart(
                "TSC Cart", "TSC", LocalTime.of(9, 0),
                LocalTime.of(22, 0), "TSC", "C-01"
        );

        FoodItem availableBiryani = new FoodItem(
                "Chicken Biryani", 120.0, "Lunch"
        );
        availableBiryani.addRating(5);
        FoodItem soldOutBiryani = new FoodItem(
                "Chicken Biryani Special", 180.0, "Lunch"
        );
        soldOutBiryani.addRating(4);
        FoodItem jagannathBiryani = new FoodItem(
                "Chicken Biryani", 110.0, "Lunch"
        );
        jagannathBiryani.addRating(3);
        FoodItem availableTea = new FoodItem("Milk Tea", 25.0, "Drink");

        salimullah.addItem(availableBiryani);
        salimullah.addItem(soldOutBiryani);
        salimullah.addDailyMenuEntry(new DailyMenuEntry(
                availableBiryani, LocalDate.now(), "Lunch", 10
        ));
        DailyMenuEntry soldOutEntry = new DailyMenuEntry(
                soldOutBiryani, LocalDate.now(), "Lunch", 2
        );
        soldOutEntry.markSoldOut();
        salimullah.addDailyMenuEntry(soldOutEntry);

        jagannath.addItem(jagannathBiryani);
        jagannath.addDailyMenuEntry(new DailyMenuEntry(
                jagannathBiryani, LocalDate.now(), "Lunch", 5
        ));
        cart.addItem(availableTea);
        cart.addDailyMenuEntry(new DailyMenuEntry(
                availableTea, LocalDate.now(), "All day", 20
        ));

        SearchService searchService = new SearchService(
                Arrays.asList(salimullah, jagannath, cart)
        );

        List<Item> byName = searchService.search("bIrYaNi");
        check(byName.size() == 3, "Name search is case-insensitive");
        check(byName.get(0) == availableBiryani,
                "In-stock item ranks before sold-out items");
        check(byName.get(1) == jagannathBiryani,
                "Other in-stock result also ranks before sold-out item");

        List<Item> byHall = searchService.search(
                "biryani", "salimullah"
        );
        check(byHall.size() == 2
                        && byHall.contains(availableBiryani)
                        && byHall.contains(soldOutBiryani),
                "Hall search limits results to the requested hall");

        List<Item> byPriceAndRating = searchService.search(
                "biryani", 130.0, 4.0
        );
        check(byPriceAndRating.size() == 1
                        && byPriceAndRating.get(0) == availableBiryani,
                "Price and minimum-rating filters are applied");

        List<Item> noMatch = searchService.search("coffee");
        check(noMatch.isEmpty(), "No matches returns an empty list");

        System.out.println("\nAll SearchService tests passed!");
    }
}
