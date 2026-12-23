
package duconnect.model.item;

import duconnect.util.FileLineCodec;

public class FoodItem extends AbstractRateableItem {

    private String category;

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
    public String toFileLine() {
        return "FOOD|" + getId() + "|" + getPrice()
                + "|" + FileLineCodec.encode(getName())
                + "|" + FileLineCodec.encode(category);
    }

    public static FoodItem fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length == 5 && parts[0].equals("FOOD")) {
            return new FoodItem(
                    Integer.parseInt(parts[1]),
                    FileLineCodec.decode(parts[3]),
                    Double.parseDouble(parts[2]),
                    FileLineCodec.decode(parts[4])
            );
        }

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
