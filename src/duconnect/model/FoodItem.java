
package duconnect.model;

public class FoodItem extends Item implements Rateable {

    private String category;
    private double totalRating;
    private int ratingCount;

    public FoodItem(String name, double price, String category) {
        super(name, price);
        setCategory(category);
    }

    // Constructor used when loading from a file
    public FoodItem(int id, String name, double price, String category) {
        super(id, name, price);
        setCategory(category);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        this.category = category.trim();
    }

    @Override
    public String getDetails() {
        return "Food: " + getName()
                + ", Price: " + getPrice()
                + ", Category: " + category;
    }

    @Override
    public void addRating(double rating) {
        if (rating < 1 || rating > 5 || !Double.isFinite(rating)) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        totalRating += rating;
        ratingCount++;
    }

    @Override
    public double getAverageRating() {
        if (ratingCount == 0) {
            return 0;
        }

        return totalRating / ratingCount;
    }

    @Override
    public int getRatingCount() {
        return ratingCount;
    }

    @Override
    public String toFileLine() {
        return getId() + "|" + getName() + "|"
                + getPrice() + "|" + category;
    }

    public static FoodItem fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid food item data.");
        }

        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        double price = Double.parseDouble(parts[2]);
        String category = parts[3];

        return new FoodItem(id, name, price, category);
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
