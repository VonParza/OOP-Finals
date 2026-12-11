package models;

public class InternationalExchangeStudent extends UniversityEntity {
    private String homeUniversity;
    private String visaStatus;
    private int totalUnits = 0;
    private boolean cleared = false;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = homeUniversity;
        this.visaStatus = visaStatus;
    }

    @Override
    public void registerToSystem() {
        System.out.println(
                "[REG] Exchange Student " + getFullName() + " from " + homeUniversity + " (Visa: " + visaStatus + ")");
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (!visaStatus.equalsIgnoreCase("ACTIVE")) {
            System.out.println("[ERROR] Cannot enroll. Visa is not ACTIVE.");
            return;
        }
        getCourses().add(courseCode + " (" + units + "u)");
        totalUnits += units;
        System.out.println("[ENROLL] Exchange student enrolled in " + courseCode);
    }

    @Override
    public void dropCourse(String courseCode) {
        getCourses().removeIf(c -> c.startsWith(courseCode));
        System.out.println("[DROP] Removed " + courseCode + " from exchange record.");
    }

    @Override
    public double calculateTuitionOrStipend() {
        double adminFee = 5000.0;
        double foreignStudentSurcharge = 7500.0;
        setBalance(adminFee + foreignStudentSurcharge);
        return getBalance();
    }

    @Override
    public void applyScholarshipOrGrant(double percentage) {
        setBalance(getBalance() - (7500.0 * percentage));
        System.out.println("[GRANT] Applied partner MOU discount to surcharge.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== EXCHANGE RECORD: " + getFullName() + " (" + homeUniversity + ") ===");
        System.out.println("Visa: " + visaStatus + " | Courses: " + getCourses() + " | Due: PHP " + getBalance());
    }

    @Override
    public void approveClearance() {
        if (getBalance() <= 0 && visaStatus.equalsIgnoreCase("ACTIVE")) {
            cleared = true;
            System.out.println("[CLEARANCE] Exchange student cleared for departure/exams.");
        } else {
            System.out.println("[CLEARANCE] HOLD: Check balance or visa status.");
        }
    }
    
    @Override
    public String getSummary() {
        return "[EXCHANGE] " + getId() + " - " + getFullName() + " (" + homeUniversity + ")";
    }

    public void setVisaStatus(String visaStatus) {
        this.visaStatus = visaStatus;
    }
}