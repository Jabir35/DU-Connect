
package duconnect.service;

import duconnect.model.user.Admin;
import duconnect.model.outlet.CampusCafe;
import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.outlet.FoodCart;
import duconnect.model.item.FoodItem;
import duconnect.model.outlet.HallCanteen;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.model.item.ProductItem;
import duconnect.model.item.Rateable;
import duconnect.model.review.Review;
import duconnect.model.user.Student;
import duconnect.model.outlet.StudentSeller;
import duconnect.model.user.User;
import duconnect.model.user.Vendor;
import duconnect.util.FileLineCodec;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FileManager {

    private final Path dataDirectory;

    public FileManager() {
        this("data");
    }

    public FileManager(String directory) {
        if (directory == null || directory.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Directory cannot be empty."
            );
        }

        dataDirectory = Path.of(directory);
    }

    // Read all non-empty lines from a file
    public List<String> readLines(String fileName)
            throws IOException {

        Path file = getFilePath(fileName);
        List<String> lines = new ArrayList<>();

        if (!Files.exists(file)) {
            return lines;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }

        return lines;
    }

    // Write lines to a file
    public void writeLines(String fileName, List<String> lines)
            throws IOException {

        if (lines == null) {
            throw new IllegalArgumentException(
                    "Lines cannot be null."
            );
        }

        Path file = getFilePath(fileName);

        Files.createDirectories(dataDirectory);

        try (BufferedWriter writer =
                     Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {

            for (String line : lines) {
                if (line == null) {
                    throw new IllegalArgumentException(
                            "A line cannot be null."
                    );
                }

                writer.write(line);
                writer.newLine();
            }
        }
    }

    // Save all users to users.txt
    public void saveUsers(List<User> users) throws IOException {

        if (users == null) {
            throw new IllegalArgumentException(
                    "User list cannot be null."
            );
        }

        List<String> lines = new ArrayList<>();

        for (User user : users) {
            if (user == null) {
                throw new IllegalArgumentException(
                        "User list contains null."
                );
            }

            lines.add(serializeUser(user));
        }

        writeLines("users.txt", lines);
    }

    // Load users from users.txt
    public List<User> loadUsers() throws IOException {

        List<String> lines = readLines("users.txt");
        List<User> users = new ArrayList<>();

        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;

            try {
                User user = deserializeUser(line);

                // Prevent duplicate IDs and emails
                boolean duplicate = false;

                for (User existing : users) {
                    if (existing.getId() == user.getId()
                            || existing.getEmail().equalsIgnoreCase(
                            user.getEmail())) {
                        duplicate = true;
                        break;
                    }
                }

                if (duplicate) {
                    throw new IllegalArgumentException(
                            "Duplicate user ID or email."
                    );
                }

                users.add(user);

            } catch (IllegalArgumentException e) {
                System.err.println(
                        "Skipping corrupted user record at line "
                                + lineNumber + ": " + e.getMessage()
                );
            }
        }

        return users;
    }

    public void saveOutlets(List<Outlet> outlets) throws IOException {
        if (outlets == null) {
            throw new IllegalArgumentException("Outlet list cannot be null.");
        }
        List<String> lines = new ArrayList<>();
        for (Outlet outlet : outlets) {
            if (outlet == null) {
                throw new IllegalArgumentException(
                        "Outlet list contains null."
                );
            }
            lines.add(outlet.toFileLine());
        }
        writeLines("outlets.txt", lines);
    }

    public List<Outlet> loadOutlets() throws IOException {
        List<Outlet> outlets = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        int lineNumber = 0;
        for (String line : readLines("outlets.txt")) {
            lineNumber++;
            try {
                String type = line.split("\\|", 2)[0];
                Outlet outlet = switch (type) {
                    case "HALL" -> HallCanteen.fromFileLine(line);
                    case "CART" -> FoodCart.fromFileLine(line);
                    case "CAFE" -> CampusCafe.fromFileLine(line);
                    case "SELLER" -> StudentSeller.fromFileLine(line);
                    default -> throw new IllegalArgumentException(
                            "Unknown outlet type."
                    );
                };
                if (!ids.add(outlet.getId())) {
                    throw new IllegalArgumentException("Duplicate outlet ID.");
                }
                outlets.add(outlet);
            } catch (RuntimeException e) {
                warnCorrupted("outlets.txt", lineNumber, e);
            }
        }
        return outlets;
    }

    /** Save items together with their owning outlet ID. */
    public void saveItems(List<Outlet> outlets) throws IOException {
        if (outlets == null) {
            throw new IllegalArgumentException("Outlet list cannot be null.");
        }
        List<String> lines = new ArrayList<>();
        for (Outlet outlet : outlets) {
            if (outlet == null) {
                throw new IllegalArgumentException(
                        "Outlet list contains null."
                );
            }
            for (Item item : outlet.getItems()) {
                String type;
                if (item instanceof FoodItem) {
                    type = "FOOD";
                } else if (item instanceof ProductItem) {
                    type = "PRODUCT";
                } else {
                    throw new IllegalArgumentException(
                            "Unsupported item type: "
                                    + item.getClass().getSimpleName()
                    );
                }
                lines.add(outlet.getId() + "|" + type + "|"
                        + FileLineCodec.encode(item.toFileLine()));
            }
        }
        writeLines("items.txt", lines);
    }

    /** Load items and attach each item to its outlet. */
    public List<Item> loadItems(List<Outlet> outlets) throws IOException {
        Map<Integer, Outlet> outletsById = indexOutlets(outlets);
        List<Item> items = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        int lineNumber = 0;
        for (String line : readLines("items.txt")) {
            lineNumber++;
            try {
                String[] parts = line.split("\\|", 3);
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Invalid item record.");
                }
                Outlet outlet = outletsById.get(Integer.parseInt(parts[0]));
                if (outlet == null) {
                    throw new IllegalArgumentException(
                            "Unknown item outlet ID."
                    );
                }
                String itemLine = FileLineCodec.decode(parts[2]);
                Item item = switch (parts[1]) {
                    case "FOOD" -> FoodItem.fromFileLine(itemLine);
                    case "PRODUCT" -> ProductItem.fromFileLine(itemLine);
                    default -> throw new IllegalArgumentException(
                            "Unknown item type."
                    );
                };
                if (!ids.add(item.getId())) {
                    throw new IllegalArgumentException("Duplicate item ID.");
                }
                outlet.addItem(item);
                items.add(item);
            } catch (RuntimeException e) {
                warnCorrupted("items.txt", lineNumber, e);
            }
        }
        return items;
    }

    public void saveDailyMenuEntries(List<Outlet> outlets)
            throws IOException {
        if (outlets == null) {
            throw new IllegalArgumentException("Outlet list cannot be null.");
        }
        List<String> lines = new ArrayList<>();
        for (Outlet outlet : outlets) {
            if (outlet == null) {
                throw new IllegalArgumentException(
                        "Outlet list contains null."
                );
            }
            for (DailyMenuEntry entry : outlet.getDailyMenuEntries()) {
                lines.add(outlet.getId() + "|" + entry.toFileLine());
            }
        }
        writeLines("daily.txt", lines);
    }

    public List<DailyMenuEntry> loadDailyMenuEntries(List<Outlet> outlets)
            throws IOException {
        Map<Integer, Outlet> outletsById = indexOutlets(outlets);
        Map<Integer, Item> itemsById = indexItems(outlets);
        List<DailyMenuEntry> entries = new ArrayList<>();
        int lineNumber = 0;
        for (String line : readLines("daily.txt")) {
            lineNumber++;
            try {
                int separator = line.indexOf('|');
                if (separator < 1 || separator == line.length() - 1) {
                    throw new IllegalArgumentException(
                            "Invalid daily menu record."
                    );
                }
                Outlet outlet = outletsById.get(
                        Integer.parseInt(line.substring(0, separator))
                );
                if (outlet == null) {
                    throw new IllegalArgumentException(
                            "Unknown daily menu outlet ID."
                    );
                }
                DailyMenuEntry entry = DailyMenuEntry.fromFileLine(
                        line.substring(separator + 1), itemsById
                );
                outlet.addDailyMenuEntry(entry);
                entries.add(entry);
            } catch (RuntimeException e) {
                warnCorrupted("daily.txt", lineNumber, e);
            }
        }
        return entries;
    }

    public void saveReviews(List<Review> reviews) throws IOException {
        if (reviews == null) {
            throw new IllegalArgumentException("Review list cannot be null.");
        }
        List<String> lines = new ArrayList<>();
        for (Review review : reviews) {
            if (review == null) {
                throw new IllegalArgumentException(
                        "Review list contains null."
                );
            }
            lines.add(review.toFileLine());
        }
        writeLines("reviews.txt", lines);
    }

    /** Load reviews and restore each item's aggregate rating. */
    public List<Review> loadReviews(List<User> users, List<Outlet> outlets)
            throws IOException {
        Map<Integer, Student> studentsById = new HashMap<>();
        if (users == null) {
            throw new IllegalArgumentException("User list cannot be null.");
        }
        for (User user : users) {
            if (user instanceof Student student) {
                studentsById.put(student.getId(), student);
            }
        }
        Map<Integer, Item> itemsById = indexItems(outlets);
        List<Review> reviews = new ArrayList<>();
        Set<String> reviewedPairs = new HashSet<>();
        int lineNumber = 0;
        for (String line : readLines("reviews.txt")) {
            lineNumber++;
            try {
                Review review = Review.fromFileLine(
                        line, studentsById, itemsById
                );
                String pair = review.getStudent().getId()
                        + ":" + review.getItem().getId();
                if (!reviewedPairs.add(pair)) {
                    throw new IllegalArgumentException(
                            "Duplicate student review for item."
                    );
                }
                ((Rateable) review.getItem()).addRating(review.getRating());
                reviews.add(review);
            } catch (RuntimeException
                     | duconnect.exception.InvalidRatingException e) {
                warnCorrupted("reviews.txt", lineNumber, e);
            }
        }
        return reviews;
    }

    private Map<Integer, Outlet> indexOutlets(List<Outlet> outlets) {
        if (outlets == null) {
            throw new IllegalArgumentException("Outlet list cannot be null.");
        }
        Map<Integer, Outlet> indexed = new HashMap<>();
        for (Outlet outlet : outlets) {
            if (outlet == null || indexed.put(outlet.getId(), outlet) != null) {
                throw new IllegalArgumentException(
                        "Outlet list contains null or duplicate IDs."
                );
            }
        }
        return indexed;
    }

    private Map<Integer, Item> indexItems(List<Outlet> outlets) {
        Map<Integer, Item> indexed = new HashMap<>();
        for (Outlet outlet : indexOutlets(outlets).values()) {
            for (Item item : outlet.getItems()) {
                if (indexed.put(item.getId(), item) != null) {
                    throw new IllegalArgumentException("Duplicate item ID.");
                }
            }
        }
        return indexed;
    }

    private void warnCorrupted(String fileName, int lineNumber,
                               Exception exception) {
        System.err.println("Skipping corrupted record in " + fileName
                + " at line " + lineNumber + ": " + exception.getMessage());
    }

    // Convert a user object into a text record
    private String serializeUser(User user) {

        String role = user.getRole().toUpperCase();

        String common = role
                + "|" + user.getId()
                + "|" + user.isActive()
                + "|" + FileLineCodec.encode(user.getName())
                + "|" + FileLineCodec.encode(user.getEmail())
                + "|" + FileLineCodec.encode(user.getPasswordHash());

        if (user instanceof Student student) {
            return common
                    + "|" + FileLineCodec.encode(student.getDepartment())
                    + "|" + FileLineCodec.encode(student.getHallName());
        }

        if (user instanceof Vendor vendor) {
            return common
                    + "|" + FileLineCodec.encode(vendor.getShopName())
                    + "|" + FileLineCodec.encode(vendor.getContactNumber());
        }

        if (user instanceof Admin admin) {
            return common
                    + "|" + FileLineCodec.encode(admin.getDesignation());
        }

        throw new IllegalArgumentException(
                "Unsupported user type: " + role
        );
    }

    // Restore a user object from a text record
    private User deserializeUser(String line) {

        String[] parts = line.split("\\|", -1);

        if (parts.length < 7) {
            throw new IllegalArgumentException(
                    "Insufficient record fields."
            );
        }

        String role = parts[0];
        int id = Integer.parseInt(parts[1]);

        boolean active;

        if (parts[2].equalsIgnoreCase("true")) {
            active = true;
        } else if (parts[2].equalsIgnoreCase("false")) {
            active = false;
        } else {
            throw new IllegalArgumentException(
                    "Invalid active status."
            );
        }

        String name = FileLineCodec.decode(parts[3]);
        String email = FileLineCodec.decode(parts[4]);
        String passwordHash = FileLineCodec.decode(parts[5]);

        switch (role) {

            case "STUDENT":
                if (parts.length != 8) {
                    throw new IllegalArgumentException(
                            "Invalid student record."
                    );
                }

                return new Student(
                        id, name, email, passwordHash, active,
                        FileLineCodec.decode(parts[6]),
                        FileLineCodec.decode(parts[7])
                );

            case "VENDOR":
                if (parts.length != 8) {
                    throw new IllegalArgumentException(
                            "Invalid vendor record."
                    );
                }

                return new Vendor(
                        id, name, email, passwordHash, active,
                        FileLineCodec.decode(parts[6]),
                        FileLineCodec.decode(parts[7])
                );

            case "ADMIN":
                if (parts.length != 7) {
                    throw new IllegalArgumentException(
                            "Invalid admin record."
                    );
                }

                return new Admin(
                        id, name, email, passwordHash, active,
                        FileLineCodec.decode(parts[6])
                );

            default:
                throw new IllegalArgumentException(
                        "Unknown user role: " + role
                );
        }
    }

    private Path getFilePath(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "File name cannot be empty."
            );
        }

        Path file = Path.of(fileName);

        if (file.isAbsolute()
                || file.getNameCount() != 1
                || fileName.equals(".")
                || fileName.equals("..")) {
            throw new IllegalArgumentException(
                    "Invalid file name."
            );
        }

        return dataDirectory.resolve(file);
    }
}
