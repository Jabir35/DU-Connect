
package duconnect.model.outlet;

import duconnect.util.FileLineCodec;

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

    public CampusCafe(int id, String name, String location,
                      LocalTime openingTime, LocalTime closingTime,
                      boolean active, String buildingName, String floor) {
        super(id, name, location, openingTime, closingTime, active);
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
    public String getLocationInfo() {
        return getLocation() + ", " + buildingName + ", " + floor;
    }

    @Override
    protected String getOutletFileType() {
        return "CAFE";
    }

    @Override
    protected String[] getOutletSpecificFields() {
        return new String[]{buildingName, floor};
    }

    public static CampusCafe fromFileLine(String line) {
        String[] parts = parseFileLine(line, "CAFE");
        return new CampusCafe(
                Integer.parseInt(parts[1]), FileLineCodec.decode(parts[3]),
                FileLineCodec.decode(parts[4]), LocalTime.parse(parts[5]),
                LocalTime.parse(parts[6]), parseActive(parts[2]),
                FileLineCodec.decode(parts[7]),
                FileLineCodec.decode(parts[8])
        );
    }
}
