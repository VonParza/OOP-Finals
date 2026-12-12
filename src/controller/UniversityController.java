package controller;

import interfaces.Auditable;
import interfaces.CreditEnrollable;
import interfaces.Discountable;
import interfaces.ResearchGrantable;
import interfaces.StipendEarner;
import models.ExternalAuditor;
import models.GraduateStudent;
import models.InternationalExchangeStudent;
import models.RegularUndergrad;
import models.TeachingAssistant;
import models.UniversityEntity;

import java.util.ArrayList;
import java.util.Scanner;

// The controller only handles the MENU and INPUT. All rules live in the models.
// Legacy main() was one giant if-else with casts; now each option is its own method.
public class UniversityController {
    // POLYMORPHISM: one list holds all 5 types as their parent type.
    private ArrayList<UniversityEntity> database = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    public UniversityController() {
        database.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        database.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        database.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
        database.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        database.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));
    }

    public void run() {
        boolean running = true;

        while (running) {
            System.out.println("\n=======================================================");
            System.out.println("   UNIVERSITY ENROLLMENT & BILLING SYSTEM (REFACTORED v2)  ");
            System.out.println("=======================================================");
            System.out.println("1. List All Registered Records");
            System.out.println("2. Register New Person");
            System.out.println("3. Enroll Course");
            System.out.println("4. Assess Tuition / Billing & Apply Grant");
            System.out.println("5. Process Payment");
            System.out.println("6. View Official Record & Check Clearance");
            System.out.println("7. Special Administrative Update");
            System.out.println("8. Drop Course");
            System.out.println("0. Exit System");

            String choice = readLine("Select option: ").trim();

            if (choice.equals("1")) {
                listRecords();
            } else if (choice.equals("2")) {
                registerPerson();
            } else if (choice.equals("3")) {
                enrollCourse();
            } else if (choice.equals("4")) {
                assessTuition();
            } else if (choice.equals("5")) {
                processPayment();
            } else if (choice.equals("6")) {
                viewRecord();
            } else if (choice.equals("7")) {
                specialUpdate();
            } else if (choice.equals("8")) {
                dropCourse();
            } else if (choice.equals("0")) {
                running = false;
                System.out.println("Shutting down University System...");
            } else {
                System.out.println("[ERROR] Invalid option.");
            }
        }
        scanner.close();
    }

    // ---------- Menu options ----------

    private void listRecords() {
        for (int i = 0; i < database.size(); i++) {
            UniversityEntity entity = database.get(i);
            // POLYMORPHISM: each class prints its own summary (legacy used 5 instanceof checks).
            System.out.println(i + ": " + entity.getSummary() + " | Balance: "
                    + entity.getBalanceText());
        }
    }

    private void registerPerson() {
        String type = readLine("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ").trim();
        // Check the type FIRST so the user doesn't type everything for nothing.
        if (!type.equals("1") && !type.equals("2") && !type.equals("3")
                && !type.equals("4") && !type.equals("5")) {
            System.out.println("[ERROR] Unknown type.");
            return;
        }

        // Fixes P3: empty values are not accepted.
        String id = readText("Enter ID: ");
        // Fixes P2: two people with the same ID.
        if (findById(id) != null) {
            System.out.println("[ERROR] ID " + id + " is already registered.");
            return;
        }
        String name = readText("Enter Full Name: ");

        UniversityEntity person;
        if (type.equals("1")) {
            person = new RegularUndergrad(id, name, readText("Enter Degree Program: "));
        } else if (type.equals("2")) {
            person = new GraduateStudent(id, name, readText("Enter Thesis Topic: "));
        } else if (type.equals("3")) {
            String uni = readText("Enter Home University: ");
            person = new InternationalExchangeStudent(id, name, uni, readVisa());
        } else if (type.equals("4")) {
            person = new TeachingAssistant(id, name, readText("Enter Assigned Course to Assist: "));
        } else {
            person = new ExternalAuditor(id, name, readText("Enter External Organization: "));
        }
        person.registerToSystem();
        database.add(person);
    }

    private void enrollCourse() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }
        String code = readText("Course Code (e.g., IT202): ");
        // Capability check: ask "what can you DO?" instead of "what class are you?".
        if (entity instanceof CreditEnrollable learner) {
            int units = readInt("Units: ");
            learner.enrollCourse(code, units);
        } else if (entity instanceof Auditable auditor) {
            // Auditors are never asked for units (fat-interface fix).
            auditor.auditCourse(code);
        }
    }

    // Fixes E6: legacy had dropCourse() but no menu option to use it.
    private void dropCourse() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }
        entity.dropCourse(readText("Course Code to drop: "));
    }

    private void assessTuition() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }
        printAssessment(entity);

        // Each type gets the RIGHT question (legacy asked everyone for a "percentage").
        if (entity instanceof Discountable d) {
            if (readYesNo("Apply Discount? (y/n): ")) {
                d.applyDiscount(readDouble("Enter discount rate (e.g., 0.20 for 20%): "));
                printAssessment(entity);
            }
        } else if (entity instanceof ResearchGrantable g) {
            if (readYesNo("Apply Research Grant? (y/n): ")) {
                g.applyResearchGrant(readDouble("Enter flat research grant in PHP: "));
                printAssessment(entity);
            }
        } else if (entity instanceof StipendEarner s) {
            System.out.println("[PAYROLL] Current monthly stipend: " + UniversityEntity.peso(s.getMonthlyStipend()));
            if (readYesNo("Raise TA stipend? (y/n): ")) {
                s.raiseStipend(readDouble("Enter raise rate (e.g., 0.10 for 10%): "));
                printAssessment(entity);
            }
        }
    }

    private void processPayment() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }
        entity.processPayment(readDouble("Enter Payment Amount (PHP): "));
    }

    private void viewRecord() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }
        entity.issueTranscriptOrRecord();
        entity.approveClearance();
    }

    private void specialUpdate() {
        UniversityEntity target = selectEntity();
        if (target == null) {
            return;
        }
        System.out.println("1. Update Thesis Topic (Grad Only)");
        System.out.println("2. Update Visa Status (Exchange Only)");
        System.out.println("3. Update Stipend Amount (TA Only)");
        String sub = readLine("Select update: ").trim();

        // Safe pattern matching: we check the type BEFORE using it (legacy cast blindly).
        if (sub.equals("1")) {
            if (target instanceof GraduateStudent grad) {
                if (grad.setThesisTopic(readLine("New Thesis Topic: "))) {
                    System.out.println("Updated successfully.");
                }
            } else {
                System.out.println("[ERROR] Selected record is not a Graduate Student.");
            }
        } else if (sub.equals("2")) {
            if (target instanceof InternationalExchangeStudent ex) {
                if (ex.setVisaStatus(readLine("New Visa Status (ACTIVE/EXPIRED): "))) {
                    System.out.println("Updated successfully.");
                }
            } else {
                System.out.println("[ERROR] Selected record is not an International Exchange Student.");
            }
        } else if (sub.equals("3")) {
            if (target instanceof StipendEarner ta) {
                if (ta.setMonthlyStipend(readDouble("New Monthly Stipend: "))) {
                    System.out.println("Updated successfully.");
                }
            } else {
                System.out.println("[ERROR] Selected record is not a Teaching Assistant.");
            }
        } else {
            System.out.println("[ERROR] Invalid update option.");
        }
    }

    // ---------- Helpers ----------

    private void printAssessment(UniversityEntity entity) {
        System.out.println("[ASSESSMENT] " + entity.getFullName()
                + " | Amount Due: " + UniversityEntity.peso(entity.calculateTuition())
                + " | Paid: " + UniversityEntity.peso(entity.getTotalPaid())
                + " | Balance: " + entity.getBalanceText());
    }

    private UniversityEntity selectEntity() {
        for (int i = 0; i < database.size(); i++) {
            System.out.println("  " + i + ": " + database.get(i).getFullName());
        }
        int idx = readInt("Enter Record Index (0 to " + (database.size() - 1) + "): ");
        if (idx < 0 || idx >= database.size()) {
            System.out.println("[ERROR] Invalid index.");
            return null;
        }
        return database.get(idx);
    }

    private UniversityEntity findById(String id) {
        for (UniversityEntity e : database) {
            if (e.getId().equalsIgnoreCase(id.trim())) {
                return e;
            }
        }
        return null;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        // If input ends (e.g. Ctrl+Z / Ctrl+D), exit cleanly instead of crashing.
        if (!scanner.hasNextLine()) {
            System.out.println("\n[INFO] No more input. Shutting down University System...");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    // Fixes P3: keeps asking until something is typed.
    private String readText(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("[ERROR] This field cannot be empty.");
        }
    }

    // Fixes P1: legacy crashed (NumberFormatException) when letters were typed.
    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt).trim());
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a whole number.");
            }
        }
    }

    // Fixes P1 for decimal inputs (money, rates).
    private double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt).trim());
                // "NaN" and "Infinity" are valid for Java but not as money.
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid number.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt).trim();
            if (answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("[ERROR] Please type y or n.");
        }
    }

    // Fixes P4 at registration: keeps asking until ACTIVE or EXPIRED.
    private String readVisa() {
        while (true) {
            String visa = readText("Enter Visa Status (ACTIVE/EXPIRED): ");
            if (visa.equalsIgnoreCase("ACTIVE") || visa.equalsIgnoreCase("EXPIRED")) {
                return visa;
            }
            System.out.println("[ERROR] Visa status must be ACTIVE or EXPIRED.");
        }
    }
}
