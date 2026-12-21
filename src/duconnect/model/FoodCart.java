
package duconnect.model;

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
    public boolean isOpenNow() {
        return isWithinOperatingHours(LocalTime.now());
    }

    @Override
    public String getLocationInfo() {
        return getLocation() + ", " + area
                + ", Cart No: " + cartNumber;
    }
}
