package models;

public class RegularUndergrad extends UniversityEntity {
    private String program;
    private int totalUnits = 0;
    private double discountRate = 0.0;
    private boolean cleared = false;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName);
        this.program = program;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Undergrad " + getFullName() + " (" + getId() + ") registered under " + program);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (totalUnits + units > 24) {
            System.out.println("[ERROR] Max unit load (24) exceeded for " + getFullName());
            return;
        }
        getCourses().add(courseCode + " (" + units + "u)");
        totalUnits += units;
        System.out.println("[ENROLL] Added " + courseCode + " to " + getFullName());
    }

    @Override
    public void dropCourse(String courseCode) {
        for (int i = 0; i < getCourses().size(); i++) {
            if (getCourses().get(i).startsWith(courseCode)) {
                getCourses().remove(i);
                totalUnits -= 3; // Hardcoded assumption
                System.out.println("[DROP] Dropped " + courseCode + " for " + getFullName());
                return;
            }
        }
        System.out.println("[WARN] Course not found.");
    }

    @Override
    public double calculateTuitionOrStipend() {
        double ratePerUnit = 1500.0;
        double miscFee = 4500.0;
        double gross = (totalUnits * ratePerUnit) + miscFee;
        setBalance(gross - (gross * discountRate));
        return getBalance();
    }

    @Override
    public void applyScholarshipOrGrant(double percentage) {
        this.discountRate = percentage;
        System.out.println("[GRANT] Applied " + (percentage * 100) + "% discount to " + getFullName());
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== OFFICIAL RECORD: " + getFullName() + " [" + getId() + "] ===");
        System.out.println("Program: " + program + " | Units: " + totalUnits);
        System.out.println("Courses: " + getCourses());
        System.out.println("Current Balance: PHP " + getBalance());
    }

    @Override
    public void approveClearance() {
        if (getBalance() <= 0) {
            cleared = true;
            System.out.println("[CLEARANCE] " + getFullName() + " is CLEARED for exams.");
        } else {
            cleared = false;
            System.out.println("[CLEARANCE] HOLD: " + getFullName() + " still owes PHP " + getBalance());
        }
    }

    @Override
    public String getSummary() {
        return "[UNDERGRAD] " + getId() + " - " + getFullName() + " (" + program + ")";
    }
}
