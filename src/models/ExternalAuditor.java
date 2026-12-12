package models;

public class ExternalAuditor extends UniversityEntity {
    private String organization;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + getFullName() + " from " + organization);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        getCourses().add(courseCode + " [AUDIT]");
        System.out.println("[AUDIT] Added " + courseCode + " to audit list.");
    }

    @Override
    public void dropCourse(String courseCode) {
        getCourses().removeIf(c -> c.startsWith(courseCode));
        System.out.println("[AUDIT] Removed " + courseCode);
    }

    @Override
    public double calculateTuitionOrStipend() {
        double gross = getCourses().size() * 2000.0;
        return gross - (gross * discountRate);
    }

    private double discountRate = 0.0;

    @Override
    public void applyScholarshipOrGrant(double percentage) {
        this.discountRate = percentage;
        System.out.println("[BILLING] Corporate partner discount applied.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + getFullName() + " ===");
        System.out.println("Audited Courses: " + getCourses());
    }

    @Override
    public void approveClearance() {
        System.out.println("[CLEARANCE] Library/Campus pass " + (getBalance() <= 0 ? "ACTIVE" : "SUSPENDED"));
    }

    @Override
    public String getSummary() {
        return "[AUDITOR] " + getId() + " - " + getFullName() + " (" + organization + ")";
    }
}