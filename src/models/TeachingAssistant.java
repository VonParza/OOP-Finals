package models;

public class TeachingAssistant extends UniversityEntity {
    private String assignedCourse;
    private int units = 0;
    private double monthlyStipend = 18000.0;
    private boolean cleared = false;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName);
        this.assignedCourse = assignedCourse;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Teaching Assistant " + getFullName() + " assigned to assist " + assignedCourse);
    }

    @Override
    public void enrollCourse(String courseCode, int u) {
        getCourses().add(courseCode + " (" + u + "u)");
        units += u;
        System.out.println("[ENROLL] TA " + getFullName() + " enrolled in " + courseCode);
    }

    @Override
    public void dropCourse(String courseCode) {
        getCourses().removeIf(c -> c.startsWith(courseCode));
        System.out.println("[DROP] TA dropped " + courseCode);
    }

    @Override
    public double calculateTuitionOrStipend() {
        double grossTuition = (units * 2800.0) + 6000.0;
        setBalance(grossTuition - monthlyStipend);
        return getBalance();
    }

    @Override
    public void applyScholarshipOrGrant(double percentage) {
        monthlyStipend += (monthlyStipend * percentage);
        System.out.println("[PAYROLL] Increased TA stipend to PHP " + monthlyStipend);
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== TA RECORD: " + getFullName() + " (Assisting: " + assignedCourse + ") ===");
        System.out.println("Enrolled: " + getCourses() + " | Net Ledger: PHP " + getBalance());
    }

    @Override
    public void approveClearance() {
        if (getBalance() <= 0) {
            cleared = true;

            System.out.println("[CLEARANCE] TA " + getFullName() + " cleared.");
        } else {
            System.out.println("[CLEARANCE] HOLD: TA owes PHP " + getBalance());
        }
    }

    @Override
    public String getSummary() {
        return "[TA] " + getId() + " - " + getFullName() + " (Assisting: " + assignedCourse + ")";
    }

    public void setMonthlyStipend(double monthlyStipend) {
        this.monthlyStipend = monthlyStipend;
    }
}