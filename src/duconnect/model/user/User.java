
package duconnect.model.user;

public abstract class User {

    private static int idCounter = 1;

    private final int id;
    private String name;
    private String email;
    private String passwordHash;
    private boolean active;

    // Normal constructor with default active status
    protected User(String name, String email, String passwordHash) {
        this(name, email, passwordHash, true);
    }

    // Normal constructor
    protected User(String name, String email,
                   String passwordHash, boolean active) {

        this(idCounter, name, email, passwordHash, active);
        idCounter++;
    }

    // Constructor used when restoring a saved user
    protected User(int id, String name, String email,
                   String passwordHash, boolean active) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        setName(name);
        setEmail(email);
        setPasswordHash(passwordHash);

        this.id = id;
        this.active = active;

        if (idCounter <= id) {
            idCounter = id + 1;
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isActive() {
        return active;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().contains("@")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        this.email = email.trim().toLowerCase();
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty.");
        }
        this.passwordHash = passwordHash;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public abstract String getRole();

    public String getDetails() {
        return "ID: " + id
                + ", Name: " + name
                + ", Email: " + email
                + ", Role: " + getRole()
                + ", Active: " + active;
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
