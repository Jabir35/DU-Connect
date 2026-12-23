
package duconnect.model.outlet;

import duconnect.util.FileLineCodec;

import java.time.LocalTime;

public class FoodCart extends Outlet {

    private String area;
    private String cartNumber;

    public FoodCart(String name, String location,
                    LocalTime openingTime, LocalTime closingTime,
                    String area, String cartNumber) {

        super(name, location, openingTime, closingTime);

        setArea(area);
        setCartNumber(cartNumber);
    }

    public FoodCart(int id, String name, String location,
                    LocalTime openingTime, LocalTime closingTime,
                    boolean active, String area, String cartNumber) {
        super(id, name, location, openingTime, closingTime, active);
        setArea(area);
        setCartNumber(cartNumber);
    }

    public String getArea() {
        return area;
    }

    public String getCartNumber() {
        return cartNumber;
    }

    public void setArea(String area) {
        if (area == null || area.trim().isEmpty()) {
            throw new IllegalArgumentException("Area cannot be empty.");
        }

        this.area = area.trim();
    }

    public void setCartNumber(String cartNumber) {
        if (cartNumber == null || cartNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Cart number cannot be empty.");
        }

        this.cartNumber = cartNumber.trim();
    }

    @Override
    public String getLocationInfo() {
        return getLocation() + ", " + area
                + ", Cart No: " + cartNumber;
    }

    @Override
    protected String getOutletFileType() {
        return "CART";
    }

    @Override
    protected String[] getOutletSpecificFields() {
        return new String[]{area, cartNumber};
    }

    public static FoodCart fromFileLine(String line) {
        String[] parts = parseFileLine(line, "CART");
        return new FoodCart(
                Integer.parseInt(parts[1]), FileLineCodec.decode(parts[3]),
                FileLineCodec.decode(parts[4]), LocalTime.parse(parts[5]),
                LocalTime.parse(parts[6]), parseActive(parts[2]),
                FileLineCodec.decode(parts[7]),
                FileLineCodec.decode(parts[8])
        );
    }
}
