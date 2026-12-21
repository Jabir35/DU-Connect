import duconnect.util.TextUtil;

public class TextUtilTest {

    public static void main(String[] args) {

        // Test 1: Normalize text
        String text = "  CHICKEN    Biryani  ";

        System.out.println("Original: " + text);
        System.out.println("Normalized: " + TextUtil.normalize(text));

        // Test 2: Match words in different order
        System.out.println("\nTest 2:");
        System.out.println(
                TextUtil.matchesAllWords(
                        "Chicken Biryani Special",
                        "biryani chicken"
                )
        );

        // Test 3: Missing word
        System.out.println("\nTest 3:");
        System.out.println(
                TextUtil.matchesAllWords(
                        "Chicken Biryani Special",
                        "chicken pizza"
                )
        );

        // Test 4: Extra spaces
        System.out.println("\nTest 4:");
        System.out.println(
                TextUtil.matchesAllWords(
                        "  Beef    Burger ",
                        "  burger   beef "
                )
        );

        // Test 5: Empty query
        System.out.println("\nTest 5:");
        System.out.println(
                TextUtil.matchesAllWords(
                        "Chicken Biryani",
                        ""
                )
        );
    }
}