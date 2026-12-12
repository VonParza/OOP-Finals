package models;

import interfaces.Discountable;

public class InternationalExchangeStudent extends EnrolledLearner implements Discountable {
    private static final double ADMIN_FEE = 5000.0;
    private static final double SURCHARGE = 7500.0;

    private String homeUniversity;
    private String visaStatus;
    private double discountRate = 0.0;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = homeUniversity;
        // Fixes P4: even at registration the visa must be ACTIVE or EXPIRED.
        if (isValidVisa(visaStatus)) {
            this.visaStatus = visaStatus.trim().toUpperCase();
        } else {
            this.visaStatus = "EXPIRED";
            System.out.println("[WARN] Invalid visa status. Saved as EXPIRED.");
        }
    }

    private static boolean isValidVisa(String status) {
        return status != null
                && (status.trim().equalsIgnoreCase("ACTIVE") || status.trim().equalsIgnoreCase("EXPIRED"));
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Exchange Student " + getFullName() + " from " + homeUniversity
                + " (Visa: " + visaStatus + ")");
    }

    // POLYMORPHISM: overrides EnrolledLearner's hook. No ACTIVE visa, no enrolling.
    @Override
    protected boolean canEnroll() {
        if (!visaStatus.equals("ACTIVE")) {
            System.out.println("[ERROR] Cannot enroll " + getFullName() + ". Visa is not ACTIVE.");
            return false;
        }
        return true;
    }

    // Flat program fee (same as legacy): the partner discount applies to the surcharge only.
    @Override
    public double calculateTuition() {
        return ADMIN_FEE + (SURCHARGE - (SURCHARGE * discountRate));
    }

    @Override
    public void applyDiscount(double rate) {
        // Fixes M5.
        if (rate < 0 || rate > 1) {
            System.out.println("[ERROR] Discount rate must be between 0 and 1 (e.g., 0.20 for 20%).");
            return;
        }
        this.discountRate = rate;
        System.out.println("[GRANT] Applied " + percent(rate) + " partner MOU discount to the surcharge.");
    }

    // Fixes P4: only ACTIVE or EXPIRED are accepted (legacy took any text, e.g. "banana").
    public boolean setVisaStatus(String visaStatus) {
        if (!isValidVisa(visaStatus)) {
            System.out.println("[ERROR] Visa status must be ACTIVE or EXPIRED. Kept as " + this.visaStatus + ".");
            return false;
        }
        this.visaStatus = visaStatus.trim().toUpperCase();
        return true;
    }

    // POLYMORPHISM: overrides the parent's clearance hook.
    @Override
    protected boolean meetsExtraClearanceRules() {
        return visaStatus.equals("ACTIVE");
    }

    @Override
    protected String getExtraHoldReason() {
        return "visa is " + visaStatus + ".";
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== EXCHANGE RECORD: " + getFullName() + " (" + homeUniversity + ") ===");
        System.out.println("Visa: " + visaStatus + " | Courses: " + getCourseList());
        System.out.println("Discount: " + percent(discountRate) + " | Paid: " + peso(getTotalPaid())
                + " | Balance: " + getBalanceText());
    }

    @Override
    public String getSummary() {
        return "[EXCHANGE] " + getId() + " - " + getFullName() + " (" + homeUniversity + ")";
    }
}
