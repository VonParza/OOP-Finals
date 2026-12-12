package models;

import interfaces.Discountable;

public class RegularUndergrad extends EnrolledLearner implements Discountable {
    private static final double RATE_PER_UNIT = 1500.0;
    private static final double MISC_FEE = 4500.0;

    private String program;
    private double discountRate = 0.0;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName);
        this.program = program;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Undergrad " + getFullName() + " (" + getId() + ") registered under " + program);
    }

    @Override
    protected int getMaxUnits() {
        return 24;
    }

    @Override
    public double calculateTuition() {
        double gross = (getTotalUnits() * RATE_PER_UNIT) + MISC_FEE;
        return gross - (gross * discountRate);
    }

    @Override
    public void applyDiscount(double rate) {
        // Fixes M5: a discount over 100% made tuition negative; below 0 made it higher.
        if (rate < 0 || rate > 1) {
            System.out.println("[ERROR] Discount rate must be between 0 and 1 (e.g., 0.20 for 20%).");
            return;
        }
        this.discountRate = rate;
        System.out.println("[GRANT] Applied " + percent(rate) + " discount to " + getFullName());
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== OFFICIAL RECORD: " + getFullName() + " [" + getId() + "] ===");
        System.out.println("Program: " + program + " | Units: " + getTotalUnits());
        System.out.println("Courses: " + getCourseList());
        System.out.println("Discount: " + percent(discountRate) + " | Paid: " + peso(getTotalPaid())
                + " | Balance: " + getBalanceText());
    }

    @Override
    public String getSummary() {
        return "[UNDERGRAD] " + getId() + " - " + getFullName() + " (" + program + ")";
    }
}
