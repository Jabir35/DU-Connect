
package duconnect.model.user;

public class Student extends User {

    private String department;
    private String hallName;

    // Constructor with default department and hall
    public Student(String name, String email, String passwordHash) {
        this(name, email, passwordHash,
                "Not specified", "Not specified");
    }

    // Main constructor
    public Student(String name, String email, String passwordHash,
                   String department, String hallName) {

        super(name, email, passwordHash);

        setDepartment(department);
        setHallName(hallName);
    }
    public Student(int id, String name, String email,
                   String passwordHash, boolean active,
                   String department, String hallName) {

        super(id, name, email, passwordHash, active);

        setDepartment(department);
        setHallName(hallName);
    }
    public String getDepartment() {
        return department;
    }

    public String getHallName() {
        return hallName;
    }

    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }

        this.department = department.trim();
    }

    public void setHallName(String hallName) {
        if (hallName == null || hallName.trim().isEmpty()) {
            throw new IllegalArgumentException("Hall name cannot be empty.");
        }

        this.hallName = hallName.trim();
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String getDetails() {
        return super.getDetails()
                + ", Department: " + department
                + ", Hall: " + hallName;
    }
}
