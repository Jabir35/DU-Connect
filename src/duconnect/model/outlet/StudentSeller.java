
package duconnect.model.outlet;

import duconnect.util.FileLineCodec;

import java.time.LocalTime;

public class StudentSeller extends Outlet {

    private String studentName;
    private String department;

    public StudentSeller(String name, String location,
                         LocalTime openingTime, LocalTime closingTime,
                         String studentName, String department) {

        super(name, location, openingTime, closingTime);

        setStudentName(studentName);
        setDepartment(department);
    }

    public StudentSeller(int id, String name, String location,
                         LocalTime openingTime, LocalTime closingTime,
                         boolean active, String studentName,
                         String department) {
        super(id, name, location, openingTime, closingTime, active);
        setStudentName(studentName);
        setDepartment(department);
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setStudentName(String studentName) {
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }

        this.studentName = studentName.trim();
    }

    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }

        this.department = department.trim();
    }

    @Override
    public String getLocationInfo() {
        return getLocation() + ", Seller: " + studentName
                + ", Department: " + department;
    }

    @Override
    protected String getOutletFileType() {
        return "SELLER";
    }

    @Override
    protected String[] getOutletSpecificFields() {
        return new String[]{studentName, department};
    }

    public static StudentSeller fromFileLine(String line) {
        String[] parts = parseFileLine(line, "SELLER");
        return new StudentSeller(
                Integer.parseInt(parts[1]), FileLineCodec.decode(parts[3]),
                FileLineCodec.decode(parts[4]), LocalTime.parse(parts[5]),
                LocalTime.parse(parts[6]), parseActive(parts[2]),
                FileLineCodec.decode(parts[7]),
                FileLineCodec.decode(parts[8])
        );
    }
}
