
package duconnect.model;

import java.time.LocalTime;

public class HallCanteen extends Outlet {

    private String hallName;
    private String floor;

    public HallCanteen(String name, String location,
                       LocalTime openingTime, LocalTime closingTime,
                       String hallName, String floor) {

        super(name, location, openingTime, closingTime);

        setHallName(hallName);
        setFloor(floor);
    }

    public String getHallName() {
        return hallName;
    }

    public String getFloor() {
        return floor;
    }

    public void setHallName(String hallName) {
        if (hallName == null || hallName.trim().isEmpty()) {
            throw new IllegalArgumentException("Hall name cannot be empty.");
        }

        this.hallName = hallName.trim();
    }

    public void setFloor(String floor) {
        if (floor == null || floor.trim().isEmpty()) {
            throw new IllegalArgumentException("Floor cannot be empty.");
        }

        this.floor = floor.trim();
    }

    @Override
    public boolean isOpenNow() {
        return isWithinOperatingHours(LocalTime.now());
    }

    @Override
    public String getLocationInfo() {
        return getLocation() + ", " + hallName + ", " + floor;
    }
}
