package models;

import interfaces.Auditable;
import interfaces.Discountable;

// Extends UniversityEntity directly (NOT EnrolledLearner): auditors take no units.
public class ExternalAuditor extends UniversityEntity implements Auditable, Discountable {
    private static final double FEE_PER_COURSE = 2000.0;

    private String organization;
    private double discountRate = 0.0;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + getFullName() + " from " + organization);
    }

    // Fixes the fat interface: legacy forced enrollCourse(code, units) on auditors,
    // who ignored the units. Now they only have auditCourse(code).
    @Override
    public void auditCourse(String courseCode) {
        if (!isValidCode(courseCode)) {
            return;
        }
        if (hasCourse(courseCode)) {
            System.out.println("[ERROR] " + getFullName() + " is already auditing " + normalize(courseCode));
            return;
        }
        addCourse(courseCode, 0);
        System.out.println("[AUDIT] Added " + normalize(courseCode) + " to audit list.");
    }

    @Override
    public double calculateTuition() {
        double gross = getCourseCount() * FEE_PER_COURSE;
        return gross - (gross * discountRate);
    }

    @Override
    public void applyDiscount(double rate) {
        // Fixes M5.
        if (rate < 0 || rate > 1) {
            System.out.println("[ERROR] Discount rate must be between 0 and 1 (e.g., 0.20 for 20%).");
            return;
        }
        this.discountRate = rate;
        System.out.println("[BILLING] Corporate partner discount of " + percent(rate) + " applied.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + getFullName() + " ===");
        System.out.println("Audited Courses: " + getCourseList());
        System.out.println("Paid: " + peso(getTotalPaid()) + " | Balance: " + getBalanceText());
    }

    @Override
    public String getSummary() {
        return "[AUDITOR] " + getId() + " - " + getFullName() + " (" + organization + ")";
    }
}
