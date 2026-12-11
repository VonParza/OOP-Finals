package models;

import java.util.ArrayList;

public abstract class UniversityEntity {
    private String id;
    private String fullName;
    private double balance = 0.0;
    private ArrayList<String> courses = new ArrayList<>();

    public UniversityEntity(String id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public double getBalance() {
        return balance;
    }

    protected void setBalance(double balance) {
        this.balance = balance;
    }

    protected ArrayList<String> getCourses() {
        return courses;
    }

    public abstract void registerToSystem();

    public abstract void enrollCourse(String courseCode, int units);

    public abstract void dropCourse(String courseCode);

    public abstract double calculateTuitionOrStipend();

    public abstract void applyScholarshipOrGrant(double percentage);

    public abstract void issueTranscriptOrRecord();

    public abstract void approveClearance();

    public abstract String getSummary();

    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        balance -= amount;
        System.out.println("[BILLING] Payment of PHP " + amount + " received. Remaining balance: PHP " + balance);
    }

    public String getGrantPrompt() {
        return "Enter discount rate (e.g., 0.20 for 20%): ";
    }
}
