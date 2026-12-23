
package duconnect.model.item;

import duconnect.util.FileLineCodec;

public class ProductItem extends AbstractRateableItem {

    private String brand;
    private String description;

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
    public String toFileLine() {
        return "PRODUCT|" + getId() + "|" + getPrice()
                + "|" + FileLineCodec.encode(getName())
                + "|" + FileLineCodec.encode(brand)
                + "|" + FileLineCodec.encode(description);
    }

    public static ProductItem fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length == 6 && parts[0].equals("PRODUCT")) {
            return new ProductItem(
                    Integer.parseInt(parts[1]),
                    FileLineCodec.decode(parts[3]),
                    Double.parseDouble(parts[2]),
                    FileLineCodec.decode(parts[4]),
                    FileLineCodec.decode(parts[5])
            );
        }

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
