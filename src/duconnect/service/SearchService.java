package duconnect.service;

import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.outlet.HallCanteen;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.model.item.Rateable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Searches outlet items and prioritizes items currently in stock. */
public class SearchService {

    private final List<Outlet> outlets;

    public SearchService(List<Outlet> outlets) {
        if (outlets == null) {
            throw new IllegalArgumentException("Outlets cannot be null.");
        }

        for (Outlet outlet : outlets) {
            if (outlet == null) {
                throw new IllegalArgumentException(
                        "Outlet list cannot contain null."
                );
            }
        }

        this.outlets = Collections.unmodifiableList(
                new ArrayList<>(outlets)
        );
    }

    /** Finds items whose names contain the supplied text. */
    public List<Item> search(String name) {
        String query = normalizeName(name);
        List<Item> matches = new ArrayList<>();

        for (Outlet outlet : outlets) {
            for (Item item : outlet.getItems()) {
                if (item.getName().toLowerCase().contains(query)) {
                    matches.add(item);
                }
            }
        }

        return prioritizeInStock(matches);
    }

    /** Finds named items offered by the requested hall canteen. */
    public List<Item> search(String name, String hall) {
        String query = normalizeName(name);
        String hallQuery = normalizeName(hall);
        List<Item> matches = new ArrayList<>();

        for (Outlet outlet : outlets) {
            if (!(outlet instanceof HallCanteen canteen)
                    || !canteen.getHallName().toLowerCase()
                    .contains(hallQuery)) {
                continue;
            }

            for (Item item : outlet.getItems()) {
                if (item.getName().toLowerCase().contains(query)) {
                    matches.add(item);
                }
            }
        }

        return prioritizeInStock(matches);
    }

    /** Finds named items within a price ceiling and rating floor. */
    public List<Item> search(String name, double maxPrice,
                             double minRating) {
        String query = normalizeName(name);

        if (!Double.isFinite(maxPrice) || maxPrice < 0) {
            throw new IllegalArgumentException(
                    "Maximum price must be a finite, non-negative value."
            );
        }
        if (!Double.isFinite(minRating) || minRating < 0 || minRating > 5) {
            throw new IllegalArgumentException(
                    "Minimum rating must be between 0 and 5."
            );
        }

        List<Item> matches = new ArrayList<>();

        for (Outlet outlet : outlets) {
            for (Item item : outlet.getItems()) {
                double rating = item instanceof Rateable rateable
                        ? rateable.getAverageRating() : 0.0;

                if (item.getName().toLowerCase().contains(query)
                        && item.getPrice() <= maxPrice
                        && rating >= minRating) {
                    matches.add(item);
                }
            }
        }

        return prioritizeInStock(matches);
    }

    private List<Item> prioritizeInStock(List<Item> items) {
        List<Item> result = new ArrayList<>(items);
        result.sort(Comparator.comparing(this::isInStock).reversed());
        return result;
    }

    private boolean isInStock(Item item) {
        LocalDate today = LocalDate.now();

        for (Outlet outlet : outlets) {
            if (!outlet.getItems().contains(item)) {
                continue;
            }

            for (DailyMenuEntry entry : outlet.getDailyMenuEntries()) {
                if (entry.getItem() == item
                        && entry.getDate().equals(today)
                        && entry.getLeft() > 0) {
                    return true;
                }
            }
        }

        return false;
    }

    private String normalizeName(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search text cannot be empty."
            );
        }

        return value.trim().toLowerCase();
    }
}
