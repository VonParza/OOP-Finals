package models;

import java.util.LinkedHashMap;

public abstract class UniversityEntity {
    private String id;
    private String fullName;
    private LinkedHashMap<String, Integer> courses = new LinkedHashMap<>();
    private double totalPaid = 0.0;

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

    protected String normalize(String code) {
        return code.trim().toUpperCase();
    }

    protected boolean hasCourse(String code) {
        return courses.containsKey(normalize(code));
    }

    protected void addCourse(String code, int units) {
        courses.put(normalize(code), units);
    }

    public int getTotalUnits() {
        int total = 0;
        for (int u : courses.values()) {
            total += u;
        }
        return total;
    }

    public int getCourseCount() {
        return courses.size();
    }

    protected String getCourseList() {
        if (courses.isEmpty()) {
            return "None";
        }
        String text = "";
        for (String code : courses.keySet()) {
            if (!text.isEmpty()) {
                text += ", ";
            }
            text += code + " (" + courses.get(code) + "u)";
        }
        return text;
    }

    protected boolean isValidCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            System.out.println("[ERROR] Course code cannot be empty.");
            return false;
        }
        return true;
    }

    protected boolean isValidUnits(int units) {
        if (units <= 0) {
            System.out.println("[ERROR] Units must be greater than 0.");
            return false;
        }
        return true;
    }

    public void dropCourse(String courseCode) {
        if (!isValidCode(courseCode)) {
            return;
        }
        if (!hasCourse(courseCode)) {
            System.out.println("[WARN] " + getFullName() + " is not enrolled in " + normalize(courseCode) + ".");
            return;
        }
        courses.remove(normalize(courseCode));
        System.out.println("[DROP] Dropped " + normalize(courseCode) + " for " + getFullName()
                + ". Balance: " + getBalanceText());
    }

    public double getBalance() {
        return Math.round((calculateTuition() - totalPaid) * 100) / 100.0;
    }

    public String getBalanceText() {
        if (getBalance() < 0) {
            return peso(0) + " (refund due: " + peso(-getBalance()) + ")";
        }
        return peso(getBalance());
    }

    public double getTotalPaid() {
        return totalPaid;
    }

    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Payment must be greater than 0.");
            return;
        }
        if (getBalance() <= 0) {
            System.out.println("[ERROR] " + getFullName() + " has no outstanding balance.");
            return;
        }
        if (amount > getBalance()) {
            System.out.println("[ERROR] Payment exceeds remaining balance of " + peso(getBalance()));
            return;
        }
        totalPaid += amount;
        System.out.println("[BILLING] Payment of " + peso(amount) + " received. Remaining balance: "
                + peso(getBalance()));
    }

    public void approveClearance() {
        if (getBalance() > 0) {
            System.out.println("[CLEARANCE] HOLD: " + getFullName() + " still owes " + peso(getBalance()));
        } else if (!meetsExtraClearanceRules()) {
            System.out.println("[CLEARANCE] HOLD: " + getFullName() + " - " + getExtraHoldReason());
        } else {
            System.out.println("[CLEARANCE] " + getFullName() + " is CLEARED.");
        }
    }

    protected boolean meetsExtraClearanceRules() {
        return true;
    }

    protected String getExtraHoldReason() {
        return "";
    }

    public static String percent(double rate) {
        return String.format("%.1f%%", rate * 100);
    }

    public static String peso(double amount) {
        return String.format("PHP %,.2f", amount);
    }

    public abstract void registerToSystem();

    public abstract double calculateTuition();

    public abstract void issueTranscriptOrRecord();

    public abstract String getSummary();
}
