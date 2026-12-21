
package duconnect.model;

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
    public boolean isOpenNow() {
        return isWithinOperatingHours(LocalTime.now());
    }

    @Override
    public String getLocationInfo() {
        return getLocation() + ", Seller: " + studentName
                + ", Department: " + department;
    }
}
