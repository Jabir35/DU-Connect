
package duconnect.model.outlet;

import duconnect.util.FileLineCodec;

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

    public HallCanteen(int id, String name, String location,
                       LocalTime openingTime, LocalTime closingTime,
                       boolean active, String hallName, String floor) {
        super(id, name, location, openingTime, closingTime, active);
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
    public String getLocationInfo() {
        return getLocation() + ", " + hallName + ", " + floor;
    }

    @Override
    protected String getOutletFileType() {
        return "HALL";
    }

    @Override
    protected String[] getOutletSpecificFields() {
        return new String[]{hallName, floor};
    }

    public static HallCanteen fromFileLine(String line) {
        String[] parts = parseFileLine(line, "HALL");
        return new HallCanteen(
                Integer.parseInt(parts[1]), FileLineCodec.decode(parts[3]),
                FileLineCodec.decode(parts[4]), LocalTime.parse(parts[5]),
                LocalTime.parse(parts[6]), parseActive(parts[2]),
                FileLineCodec.decode(parts[7]),
                FileLineCodec.decode(parts[8])
        );
    }
}
