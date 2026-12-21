
package duconnect.model;

public class ProductItem extends Item implements Rateable {

    private String brand;
    private String description;
    private double totalRating;
    private int ratingCount;

    public ProductItem(String name, double price,
                       String brand, String description) {
        super(name, price);
        setBrand(brand);
        setDescription(description);
    }

    // Constructor used when loading from a file
    public ProductItem(int id, String name, double price,
                       String brand, String description) {
        super(id, name, price);
        setBrand(brand);
        setDescription(description);
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }

        this.brand = brand.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }

        this.description = description.trim();
    }

    @Override
    public String getDetails() {
        return "Product: " + getName()
                + ", Price: " + getPrice()
                + ", Brand: " + brand
                + ", Description: " + description;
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
                + getPrice() + "|" + brand + "|" + description;
    }

    public static ProductItem fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid product item data.");
        }

        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        double price = Double.parseDouble(parts[2]);
        String brand = parts[3];
        String description = parts[4];

        return new ProductItem(id, name, price, brand, description);
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
