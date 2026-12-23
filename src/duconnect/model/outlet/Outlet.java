package duconnect.model.outlet;

import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.item.Item;
import duconnect.util.FileLineCodec;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Outlet {

    private static int idCounter = 1;

    private final int id;
    private String name;
    private String location;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private boolean active;

    // Items and daily menu entries owned by this outlet
    private final ArrayList<Item> items;
    private final ArrayList<DailyMenuEntry> entries;

    public Outlet(String name, String location,
                  LocalTime openingTime, LocalTime closingTime) {

        this(nextId(), name, location, openingTime, closingTime, true);
    }

    protected Outlet(int id, String name, String location,
                     LocalTime openingTime, LocalTime closingTime,
                     boolean active) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid outlet ID.");
        }

        setName(name);
        setLocation(location);
        setOperatingHours(openingTime, closingTime);

        this.id = id;
        this.active = active;
        if (id >= idCounter) {
            idCounter = id + 1;
        }

        this.items = new ArrayList<>();
        this.entries = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public boolean isActive() {
        return active;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Outlet name cannot be empty.");
        }

        this.name = name.trim();
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }

        this.location = location.trim();
    }

    public void setOperatingHours(LocalTime openingTime,
                                  LocalTime closingTime) {

        if (openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Operating times cannot be null.");
        }

        if (openingTime.equals(closingTime)) {
            throw new IllegalArgumentException(
                    "Opening and closing times cannot be the same."
            );
        }

        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Add an item to this outlet
    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (!items.contains(item)) {
            items.add(item);
        }
    }

    // Add a daily menu entry belonging to this outlet
    public void addDailyMenuEntry(DailyMenuEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException(
                    "Daily menu entry cannot be null."
            );
        }

        if (!items.contains(entry.getItem())) {
            throw new IllegalArgumentException(
                    "The entry's item must belong to this outlet."
            );
        }

        entries.add(entry);
    }

    // Return read-only views of the collections
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<DailyMenuEntry> getDailyMenuEntries() {
        return Collections.unmodifiableList(entries);
    }

    // Common opening-hours calculation for all outlet types
    protected boolean isWithinOperatingHours(LocalTime currentTime) {

        if (currentTime == null || !active) {
            return false;
        }

        // Normal hours, for example 8:00 AM to 8:00 PM
        if (openingTime.isBefore(closingTime)) {
            return !currentTime.isBefore(openingTime)
                    && currentTime.isBefore(closingTime);
        }

        // Overnight hours, for example 8:00 PM to 2:00 AM
        return !currentTime.isBefore(openingTime)
                || currentTime.isBefore(closingTime);
    }

    public boolean isOpenNow() {
        return isWithinOperatingHours(LocalTime.now());
    }

    public abstract String getLocationInfo();

    public String toFileLine() {
        String[] fields = getOutletSpecificFields();
        StringBuilder line = new StringBuilder()
                .append(getOutletFileType())
                .append('|').append(id)
                .append('|').append(active)
                .append('|').append(FileLineCodec.encode(name))
                .append('|').append(FileLineCodec.encode(location))
                .append('|').append(openingTime)
                .append('|').append(closingTime);
        for (String field : fields) {
            line.append('|').append(FileLineCodec.encode(field));
        }
        return line.toString();
    }

    protected String getOutletFileType() {
        throw new UnsupportedOperationException(
                "This outlet type does not support file serialization."
        );
    }

    protected String[] getOutletSpecificFields() {
        throw new UnsupportedOperationException(
                "This outlet type does not support file serialization."
        );
    }

    protected static String[] parseFileLine(String line, String expectedType) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 9 || !parts[0].equals(expectedType)) {
            throw new IllegalArgumentException("Invalid outlet data.");
        }
        parseActive(parts[2]);
        return parts;
    }

    protected static boolean parseActive(String value) {
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("Invalid outlet active status.");
    }

    private static int nextId() {
        return idCounter++;
    }

    public String getDetails() {
        return "ID: " + id
                + ", Name: " + name
                + ", Location: " + getLocationInfo()
                + ", Opening: " + openingTime
                + ", Closing: " + closingTime
                + ", Active: " + active
                + ", Currently open: " + isOpenNow();
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
