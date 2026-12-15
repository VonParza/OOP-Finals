package models;

import interfaces.StipendEarner;

public class TeachingAssistant extends EnrolledLearner implements StipendEarner {
    private static final double RATE_PER_UNIT = 2800.0;
    private static final double BASE_FEE = 6000.0;

    private String assignedCourse;
    private double monthlyStipend = 18000.0;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName);
        this.assignedCourse = assignedCourse;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Teaching Assistant " + getFullName() + " assigned to assist " + assignedCourse);
    }

    @Override
    public double calculateTuition() {
        double gross = (getTotalUnits() * RATE_PER_UNIT) + BASE_FEE;
        return Math.max(0, gross - monthlyStipend);
    }

    @Override
    public double getMonthlyStipend() {
        return monthlyStipend;
    }

    @Override
    public boolean setMonthlyStipend(double amount) {
        if (amount < 0) {
            System.out.println("[ERROR] Stipend cannot be negative.");
            return false;
        }
        this.monthlyStipend = amount;
        return true;
    }

    @Override
    public void raiseStipend(double percentage) {
        if (percentage < 0 || percentage > 1) {
            System.out.println("[ERROR] Raise must be between 0 and 1 (e.g., 0.10 for 10%).");
            return;
        }
        monthlyStipend += monthlyStipend * percentage;
        System.out.println("[PAYROLL] Increased TA stipend to " + peso(monthlyStipend));
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== TA RECORD: " + getFullName() + " (Assisting: " + assignedCourse + ") ===");
        System.out.println("Enrolled: " + getCourseList() + " | Units: " + getTotalUnits());
        System.out.println("Monthly Stipend: " + peso(monthlyStipend) + " | Paid: " + peso(getTotalPaid())
                + " | Balance: " + getBalanceText());
    }

    @Override
    public String getSummary() {
        return "[TA] " + getId() + " - " + getFullName() + " (Assisting: " + assignedCourse + ")";
    }
}
