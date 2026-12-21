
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

    // Calculate the Levenshtein edit distance between two strings
    public static int editDistance(String a, String b) {

        String first = normalize(a);
        String second = normalize(b);

        int m = first.length();
        int n = second.length();

        int[][] dp = new int[m + 1][n + 1];

        // Initialize the first column
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }

        // Initialize the first row
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }

        // Calculate the minimum edit distance
        for (int i = 1; i <= m; i++) {

            for (int j = 1; j <= n; j++) {

                if (first.charAt(i - 1) == second.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {

                    int insertion = dp[i][j - 1];
                    int deletion = dp[i - 1][j];
                    int substitution = dp[i - 1][j - 1];

                    dp[i][j] = 1 + Math.min(
                            insertion,
                            Math.min(deletion, substitution)
                    );
                }
            }
        }

        return dp[m][n];
    }

    // Check whether two strings have an edit distance of 2 or less
    public static boolean isCloseMatch(String a, String b) {
        return editDistance(a, b) <= 2;
    }
}
