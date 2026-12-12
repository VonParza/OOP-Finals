package models;

import java.util.LinkedHashMap;

// ABSTRACTION: the "idea" of a person in the system. It can't be created by itself
// (abstract); it only holds what EVERY record has, and forces each child to fill in
// the parts that differ (the abstract methods at the bottom).
public abstract class UniversityEntity {
    // ENCAPSULATION: all fields are private (legacy had them public).
    private String id;
    private String fullName;
    // Fixes E1/E4/E5: each course is stored WITH its units (code -> units),
    // instead of the text "IT101 (3u)". LinkedHashMap keeps the order they were added.
    private LinkedHashMap<String, Integer> courses = new LinkedHashMap<>();
    // Fixes M1/M2/M8: we store only what was PAID. The balance is computed from it.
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

    // ---------- Courses (shared by every child = INHERITANCE) ----------

    // Fixes E4: "it101", " IT101 " and "IT101" all become the same key.
    protected String normalize(String code) {
        return code.trim().toUpperCase();
    }

    protected boolean hasCourse(String code) {
        return courses.containsKey(normalize(code));
    }

    protected void addCourse(String code, int units) {
        courses.put(normalize(code), units);
    }

    // Fixes E1/E2: units are always the sum of the real courses, never a separate
    // counter that can drift (no more "totalUnits -= 3").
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

    // Text for records, e.g. "IT101 (3u), PE1 (2u)".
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

    // Fixes E7: blocks empty course codes.
    protected boolean isValidCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            System.out.println("[ERROR] Course code cannot be empty.");
            return false;
        }
        return true;
    }

    // Fixes M4: blocks 0 or negative units.
    protected boolean isValidUnits(int units) {
        if (units <= 0) {
            System.out.println("[ERROR] Units must be greater than 0.");
            return false;
        }
        return true;
    }

    // Fixes E2/E3/E4 + duplicate code: ONE drop method for all 5 classes.
    // Exact key match (no startsWith), and units go down automatically.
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

    // ---------- Billing (shared) ----------

    // Fixes M1/M2/M6: balance is DERIVED = what you owe minus what you paid.
    // Re-assessing can no longer erase payments, and discounts never "vanish".
    // Rounded to centavos so 0.1 + 0.2 style errors can't block clearance.
    public double getBalance() {
        return Math.round((calculateTuition() - totalPaid) * 100) / 100.0;
    }

    // If a course is dropped AFTER paying, they paid more than they owe now:
    // show it as a refund instead of a confusing negative balance.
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
        // Fixes M8: no overpaying.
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

    // Fixes D1 + duplicate code: ONE clearance rule for everyone
    // (legacy had 5 copies and a "cleared" field nobody ever read).
    public void approveClearance() {
        if (getBalance() > 0) {
            System.out.println("[CLEARANCE] HOLD: " + getFullName() + " still owes " + peso(getBalance()));
        } else if (!meetsExtraClearanceRules()) {
            System.out.println("[CLEARANCE] HOLD: " + getFullName() + " - " + getExtraHoldReason());
        } else {
            System.out.println("[CLEARANCE] " + getFullName() + " is CLEARED.");
        }
    }

    // POLYMORPHISM hook: most people have no extra rule. A child can @Override this
    // (InternationalExchangeStudent requires an ACTIVE visa).
    protected boolean meetsExtraClearanceRules() {
        return true;
    }

    protected String getExtraHoldReason() {
        return "";
    }

    // Shows a rate as "20.0%" (0.07 * 100 would print 7.000000000000001).
    public static String percent(double rate) {
        return String.format("%.1f%%", rate * 100);
    }

    // Shows money as "PHP 9,000.00".
    public static String peso(double amount) {
        return String.format("PHP %,.2f", amount);
    }

    // ---------- What each child MUST define (ABSTRACTION + POLYMORPHISM) ----------

    public abstract void registerToSystem();

    // Renamed from calculateTuitionOrStipend: it now only computes what is owed.
    public abstract double calculateTuition();

    public abstract void issueTranscriptOrRecord();

    // Replaces the legacy 5-branch instanceof chain in option 1.
    public abstract String getSummary();
}
