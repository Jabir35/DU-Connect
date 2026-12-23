
package duconnect.service;

import duconnect.model.Admin;
import duconnect.model.Student;
import duconnect.model.User;
import duconnect.model.Vendor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class FileManager {

    private final Path dataDirectory;

    private static final Base64.Encoder ENCODER =
            Base64.getEncoder();

    private static final Base64.Decoder DECODER =
            Base64.getDecoder();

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

    // Convert a user object into a text record
    private String serializeUser(User user) {

        String role = user.getRole().toUpperCase();

        String common = role
                + "|" + user.getId()
                + "|" + user.isActive()
                + "|" + encode(user.getName())
                + "|" + encode(user.getEmail())
                + "|" + encode(user.getPasswordHash());

        if (user instanceof Student student) {
            return common
                    + "|" + encode(student.getDepartment())
                    + "|" + encode(student.getHallName());
        }

        if (user instanceof Vendor vendor) {
            return common
                    + "|" + encode(vendor.getShopName())
                    + "|" + encode(vendor.getContactNumber());
        }

        if (user instanceof Admin admin) {
            return common
                    + "|" + encode(admin.getDesignation());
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

        String name = decode(parts[3]);
        String email = decode(parts[4]);
        String passwordHash = decode(parts[5]);

        switch (role) {

            case "STUDENT":
                if (parts.length != 8) {
                    throw new IllegalArgumentException(
                            "Invalid student record."
                    );
                }

                return new Student(
                        id, name, email, passwordHash, active,
                        decode(parts[6]), decode(parts[7])
                );

            case "VENDOR":
                if (parts.length != 8) {
                    throw new IllegalArgumentException(
                            "Invalid vendor record."
                    );
                }

                return new Vendor(
                        id, name, email, passwordHash, active,
                        decode(parts[6]), decode(parts[7])
                );

            case "ADMIN":
                if (parts.length != 7) {
                    throw new IllegalArgumentException(
                            "Invalid admin record."
                    );
                }

                return new Admin(
                        id, name, email, passwordHash, active,
                        decode(parts[6])
                );

            default:
                throw new IllegalArgumentException(
                        "Unknown user role: " + role
                );
        }
    }

    private String encode(String value) {
        return ENCODER.encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {
        return new String(
                DECODER.decode(value),
                StandardCharsets.UTF_8
        );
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
