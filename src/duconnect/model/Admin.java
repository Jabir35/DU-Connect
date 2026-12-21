
package duconnect.model;

public class Admin extends User {

    private String designation;

    // Constructor with default designation
    public Admin(String name, String email, String passwordHash) {
        this(name, email, passwordHash, "System Administrator");
    }

    // Main constructor
    public Admin(String name, String email, String passwordHash,
                 String designation) {

        super(name, email, passwordHash);

        setDesignation(designation);
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        if (designation == null || designation.trim().isEmpty()) {
            throw new IllegalArgumentException("Designation cannot be empty.");
        }

        this.designation = designation.trim();
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String getDetails() {
        return super.getDetails()
                + ", Designation: " + designation;
    }
}
