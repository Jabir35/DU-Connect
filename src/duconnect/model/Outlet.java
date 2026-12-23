package duconnect.model;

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

        setName(name);
        setLocation(location);
        setOperatingHours(openingTime, closingTime);

        this.id = idCounter++;
        this.active = true;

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

    public abstract boolean isOpenNow();

    public abstract String getLocationInfo();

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