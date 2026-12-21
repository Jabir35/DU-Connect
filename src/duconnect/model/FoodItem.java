package duconnect.model;

public class FoodItem {

    // Private fields
    private String name;
    private double price;
    private String category;

    // Constructor
    public FoodItem(String name, double price, String category) {
        setName(name);
        setPrice(price);
        setCategory(category);
    }

    // Getter for name
    public String getName() {
        return name;
    }

    // Setter for name
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Food name cannot be empty.");
        }

        this.name = name.trim();
    }

    // Getter for price
    public double getPrice() {
        return price;
    }

    // Setter for price
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }

        this.price = price;
    }

    // Getter for category
    public String getCategory() {
        return category;
    }

    // Setter for category
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        this.category = category.trim();
    }

    // Convert object into a text line
    public String toFileLine() {
        return name + "|" + price + "|" + category;
    }

    // Create object from a text line
    public static FoodItem fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Input line cannot be null.");
        }

        String[] parts = line.split("\\|", -1);

        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid food item data.");
        }

        String name = parts[0].trim();
        double price = Double.parseDouble(parts[1].trim());
        String category = parts[2].trim();

        return new FoodItem(name, price, category);
    }

    // Display food item
    @Override
    public String toString() {
        return "FoodItem{" +
                "name='" + name + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                '}';
    }
}