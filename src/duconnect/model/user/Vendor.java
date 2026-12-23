
package duconnect.model.user;

public class Vendor extends User {

    private String shopName;
    private String contactNumber;

    // Constructor with default contact number
    public Vendor(String name, String email, String passwordHash,
                  String shopName) {

        this(name, email, passwordHash, shopName, "Not provided");
    }

    // Main constructor
    public Vendor(String name, String email, String passwordHash,
                  String shopName, String contactNumber) {

        super(name, email, passwordHash);

        setShopName(shopName);
        setContactNumber(contactNumber);
    }
    public Vendor(int id, String name, String email,
                  String passwordHash, boolean active,
                  String shopName, String contactNumber) {

        super(id, name, email, passwordHash, active);

        setShopName(shopName);
        setContactNumber(contactNumber);
    }

    public String getShopName() {
        return shopName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setShopName(String shopName) {
        if (shopName == null || shopName.trim().isEmpty()) {
            throw new IllegalArgumentException("Shop name cannot be empty.");
        }

        this.shopName = shopName.trim();
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number cannot be empty.");
        }

        this.contactNumber = contactNumber.trim();
    }

    @Override
    public String getRole() {
        return "Vendor";
    }

    @Override
    public String getDetails() {
        return super.getDetails()
                + ", Shop: " + shopName
                + ", Contact: " + contactNumber;
    }
}
