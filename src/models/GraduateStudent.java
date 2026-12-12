package models;

import interfaces.ResearchGrantable;

public class GraduateStudent extends EnrolledLearner implements ResearchGrantable {
    private static final double RATE_PER_UNIT = 2800.0;
    private static final double BASE_FEE = 6000.0;

    private String thesisTopic;
    private double researchGrant = 0.0;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        this.thesisTopic = thesisTopic;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Grad Student " + getFullName() + " (" + getId() + ") | Thesis: " + thesisTopic);
    }

    @Override
    protected int getMaxUnits() {
        return 12;
    }

    @Override
    public double calculateTuition() {
        double gross = (getTotalUnits() * RATE_PER_UNIT) + BASE_FEE;
        // A grant bigger than the bill means PHP 0 due, never negative.
        return Math.max(0, gross - researchGrant);
    }

    @Override
    public void applyResearchGrant(double amount) {
        // Fixes M9: a negative grant would RAISE the bill.
        if (amount < 0) {
            System.out.println("[ERROR] Research grant cannot be negative.");
            return;
        }
        this.researchGrant = amount;
        System.out.println("[GRANT] Research grant set to " + peso(amount) + " for " + getFullName());
    }

    // ENCAPSULATION: returns false so the controller knows not to say "Updated".
    public boolean setThesisTopic(String thesisTopic) {
        if (thesisTopic == null || thesisTopic.trim().isEmpty()) {
            System.out.println("[ERROR] Thesis topic cannot be empty.");
            return false;
        }
        this.thesisTopic = thesisTopic.trim();
        return true;
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== GRADUATE RECORD: " + getFullName() + " [" + getId() + "] ===");
        System.out.println("Thesis: " + thesisTopic + " | Units: " + getTotalUnits());
        System.out.println("Courses: " + getCourseList());
        System.out.println("Research Grant: " + peso(researchGrant) + " | Paid: " + peso(getTotalPaid())
                + " | Balance: " + getBalanceText());
    }

    @Override
    public String getSummary() {
        return "[GRAD] " + getId() + " - " + getFullName() + " (Thesis: " + thesisTopic + ")";
    }
}
