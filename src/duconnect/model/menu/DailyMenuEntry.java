
package duconnect.model.menu;

import duconnect.exception.ItemSoldOutException;
import duconnect.model.item.Item;
import duconnect.util.FileLineCodec;

import java.time.LocalDate;
import java.util.Map;

public class DailyMenuEntry {

    private final Item item;
    private final LocalDate date;
    private final String slot;
    private final int prepared;
    private int left;

    public DailyMenuEntry(Item item, LocalDate date, String slot,
                          int prepared) {

        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        if (slot == null || slot.trim().isEmpty()) {
            throw new IllegalArgumentException("Slot cannot be empty.");
        }

        if (prepared < 0) {
            throw new IllegalArgumentException(
                    "Prepared quantity cannot be negative."
            );
        }

        this.item = item;
        this.date = date;
        this.slot = slot.trim();
        this.prepared = prepared;
        this.left = prepared;
    }

    public void reduceStock(int qty) throws ItemSoldOutException {

        if (qty <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        if (left == 0 || qty > left) {
            throw new ItemSoldOutException(
                    "Not enough stock available for " + item.getName()
            );
        }

        left -= qty;
    }

    public void markSoldOut() {
        left = 0;
    }

    /** Set the remaining quantity without exceeding the prepared amount. */
    public void updateStock(int remainingQuantity) {
        if (remainingQuantity < 0 || remainingQuantity > prepared) {
            throw new IllegalArgumentException(
                    "Remaining quantity must be between zero and prepared quantity."
            );
        }

        left = remainingQuantity;
    }

    public Item getItem() {
        return item;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSlot() {
        return slot;
    }

    public int getPrepared() {
        return prepared;
    }

    public int getLeft() {
        return left;
    }

    public boolean isSoldOut() {
        return left == 0;
    }

    public String toFileLine() {
        return item.getId() + "|" + date + "|"
                + FileLineCodec.encode(slot)
                + "|" + prepared + "|" + left;
    }

    public static DailyMenuEntry fromFileLine(
            String line, Map<Integer, Item> itemsById) {
        if (itemsById == null) {
            throw new IllegalArgumentException("Item map cannot be null.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid daily menu data.");
        }

        int itemId = Integer.parseInt(parts[0]);
        Item item = itemsById.get(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown menu item ID.");
        }
        String slot = FileLineCodec.decode(parts[2]);
        DailyMenuEntry entry = new DailyMenuEntry(
                item, LocalDate.parse(parts[1]), slot,
                Integer.parseInt(parts[3])
        );
        entry.updateStock(Integer.parseInt(parts[4]));
        return entry;
    }

    @Override
    public String toString() {
        return item.getName()
                + " | " + date
                + " | " + slot
                + " | Prepared: " + prepared
                + " | Left: " + left;
    }
}
