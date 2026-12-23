
import duconnect.util.TextUtil;

public class TextUtilTest {

    public static void main(String[] args) {

        // Test normalize()
        System.out.println("Normalize: " +
                TextUtil.normalize("  Chicken   Biryani  "));

        // Test matchesAllWords()
        System.out.println("Matches all words: " +
                TextUtil.matchesAllWords(
                        "Chicken Biryani Special",
                        "Biryani Chicken"
                ));

        System.out.println("Does not match all words: " +
                TextUtil.matchesAllWords(
                        "Chicken Biryani",
                        "Chicken Pizza"
                ));

        // Test editDistance()
        System.out.println("Edit distance (cat, cut): " +
                TextUtil.editDistance("cat", "cut"));

        System.out.println("Edit distance (kitten, sitting): " +
                TextUtil.editDistance("kitten", "sitting"));

        System.out.println("Edit distance (same text): " +
                TextUtil.editDistance("biryani", "biryani"));

        // Test isCloseMatch()
        System.out.println("Close match (cat, cut): " +
                TextUtil.isCloseMatch("cat", "cut"));

        System.out.println("Close match (cat, dog): " +
                TextUtil.isCloseMatch("cat", "dog"));

        System.out.println("Close match (kitten, sitting): " +
                TextUtil.isCloseMatch("kitten", "sitting"));
    }
}
