package duconnect.util;

public class TextUtil {

    // Normalize text before comparison
    public static String normalize(String text) {

        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null.");
        }

        return text.trim()
                .toLowerCase()
                .replaceAll("\\s+", " ");
    }

    // Check whether all query words exist in the text
    public static boolean matchesAllWords(String text, String query) {

        String normalizedText = normalize(text);
        String normalizedQuery = normalize(query);

        if (normalizedText.isEmpty() || normalizedQuery.isEmpty()) {
            return false;
        }

        String[] textWords = normalizedText.split(" ");
        String[] queryWords = normalizedQuery.split(" ");

        for (String queryWord : queryWords) {

            boolean found = false;

            for (String textWord : textWords) {

                if (textWord.equals(queryWord)) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                return false;
            }
        }

        return true;
    }
}