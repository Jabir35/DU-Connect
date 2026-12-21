
package duconnect.model;

import java.time.LocalTime;

public class CampusCafe extends Outlet {

    private String buildingName;
    private String floor;

    public CampusCafe(String name, String location,
                      LocalTime openingTime, LocalTime closingTime,
                      String buildingName, String floor) {

        super(name, location, openingTime, closingTime);

        setBuildingName(buildingName);
        setFloor(floor);
    }

    public String getBuildingName() {
        return buildingName;
    }

    public String getFloor() {
        return floor;
    }

    public void setBuildingName(String buildingName) {
        if (buildingName == null || buildingName.trim().isEmpty()) {
            throw new IllegalArgumentException("Building name cannot be empty.");
        }

        this.buildingName = buildingName.trim();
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
        return getLocation() + ", " + buildingName + ", " + floor;
    }
}
