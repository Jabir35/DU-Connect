
package duconnect.model.item;

public abstract class Item {

    private static int idCounter = 1;

    private final int id;
    private String name;
    private double price;

    // Constructor for creating a new item
    public Item(String name, double price) {
        setName(name);
        setPrice(price);

        this.id = idCounter++;
    }

    // Constructor for loading an existing item with its original ID
    protected Item(int id, String name, double price) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid item ID.");
        }

        setName(name);
        setPrice(price);

        this.id = id;

        if (id >= idCounter) {
            idCounter = id + 1;
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        this.name = name.trim();
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException("Price must be positive.");
        }

        this.price = price;
    }

    public abstract String getDetails();

    public abstract String toFileLine();
}
