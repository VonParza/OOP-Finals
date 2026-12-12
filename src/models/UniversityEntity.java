package models;

import java.util.ArrayList;

public abstract class UniversityEntity {
    private String id;
    private String fullName;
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

    private double totalPaid = 0.0;

    protected ArrayList<String> getCourses() {
        return courses;
    }

    public double getBalance() {
        return calculateTuitionOrStipend() - totalPaid;
    }

    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        if (amount > getBalance()) {
            System.out.println("[ERROR] Payment exceeds remaining balance of PHP " + getBalance());
            return;
        }
        totalPaid += amount; // add amount to totalPaid
        System.out.println("[BILLING] Payment of PHP " + amount + " received. Remaining balance: PHP " + getBalance());
    }

    public abstract void registerToSystem();

    public abstract void enrollCourse(String courseCode, int units);

    public abstract void dropCourse(String courseCode);

    public abstract double calculateTuitionOrStipend();

    public abstract void applyScholarshipOrGrant(double percentage);

    public abstract void issueTranscriptOrRecord();

    public abstract void approveClearance();

    public abstract String getSummary();

    public String getGrantPrompt() {
        return "Enter discount rate (e.g., 0.20 for 20%): ";
    }
}
