package controller;

import models.ExternalAuditor;
import models.GraduateStudent;
import models.InternationalExchangeStudent;
import models.RegularUndergrad;
import models.TeachingAssistant;
import models.UniversityEntity;

import java.util.ArrayList;
import java.util.Scanner;
import models.*;

public class UniversityController {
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
            System.out.println("0. Exit System");
            System.out.print("Select option: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                for (int i = 0; i < database.size(); i++) {
                    UniversityEntity entity = database.get(i);

                    System.out.println(i + ": " + entity.getSummary());

                }
            } else if (choice.equals("2")) {
                System.out.print("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
                String type = scanner.nextLine();
                System.out.print("Enter ID: ");
                String id = scanner.nextLine();
                System.out.print("Enter Full Name: ");
                String name = scanner.nextLine();

                if (type.equals("1")) {
                    System.out.print("Enter Degree Program: ");
                    String prog = scanner.nextLine();
                    RegularUndergrad u = new RegularUndergrad(id, name, prog);
                    u.registerToSystem();
                    database.add(u);
                } else if (type.equals("2")) {
                    System.out.print("Enter Thesis Topic: ");
                    String topic = scanner.nextLine();
                    GraduateStudent g = new GraduateStudent(id, name, topic);
                    g.registerToSystem();
                    database.add(g);
                } else if (type.equals("3")) {
                    System.out.print("Enter Home University: ");
                    String uni = scanner.nextLine();
                    System.out.print("Enter Visa Status (ACTIVE/EXPIRED): ");
                    String visa = scanner.nextLine();
                    InternationalExchangeStudent ex = new InternationalExchangeStudent(id, name, uni, visa);
                    ex.registerToSystem();
                    database.add(ex);
                } else if (type.equals("4")) {
                    System.out.print("Enter Assigned Course to Assist: ");
                    String course = scanner.nextLine();
                    TeachingAssistant ta = new TeachingAssistant(id, name, course);
                    ta.registerToSystem();
                    database.add(ta);
                } else if (type.equals("5")) {
                    System.out.print("Enter External Organization: ");
                    String org = scanner.nextLine();
                    ExternalAuditor au = new ExternalAuditor(id, name, org);
                    au.registerToSystem();
                    database.add(au);
                } else {
                    System.out.println("[ERROR] Unknown type.");
                }
            } else if (choice.equals("3")) {
                UniversityEntity entity = selectEntity();
                if (entity != null) {
                    System.out.print("Course Code (e.g., IT202): ");
                    String code = scanner.nextLine();
                    System.out.print("Units: ");
                    int units = Integer.parseInt(scanner.nextLine());
                    entity.enrollCourse(code, units);
                }
            } else if (choice.equals("4")) {
                UniversityEntity entity = selectEntity();
                if (entity != null) {
                    double initialDue = entity.calculateTuitionOrStipend();
                    System.out.println("[ASSESSMENT] Initial Computed Amount: PHP " + initialDue);
                    System.out.print("Apply Grant/Discount? (y/n): ");
                    if (scanner.nextLine().equalsIgnoreCase("y")) {
                        System.out.print(entity.getGrantPrompt());
                        double val = Double.parseDouble(scanner.nextLine());
                        entity.applyScholarshipOrGrant(val);
                        System.out.println("[ASSESSMENT] Updated Amount: PHP " + entity.calculateTuitionOrStipend());
                    }
                }
            } else if (choice.equals("5")) {
                UniversityEntity entity = selectEntity();
                if (entity != null) {
                    System.out.print("Enter Payment Amount (PHP): ");
                    double amt = Double.parseDouble(scanner.nextLine());
                    entity.processPayment(amt);
                }
            } else if (choice.equals("6")) {
                UniversityEntity entity = selectEntity();
                if (entity != null) {
                    entity.issueTranscriptOrRecord();
                    entity.approveClearance();
                }
            } else if (choice.equals("7")) {
                UniversityEntity target = selectEntity();
                if (target == null)
                    continue;
                System.out.println("1. Update Thesis Topic (Grad Only)");
                System.out.println("2. Update Visa Status (Exchange Only)");
                System.out.println("3. Update Stipend Amount (TA Only)");
                String sub = scanner.nextLine();

                if (sub.equals("1")) {
                    if (target instanceof GraduateStudent grad) {
                        System.out.print("New Thesis Topic: ");
                        grad.setThesisTopic(scanner.nextLine());
                        System.out.println("Updated successfully.");
                    } else {
                        System.out.println("[ERROR] Selected record is not a Graduate Student.");
                    }

                } else if (sub.equals("2")) {
                    if (target instanceof InternationalExchangeStudent ex) {
                        System.out.print("New Visa Status: ");
                        ex.setVisaStatus(scanner.nextLine());
                        System.out.println("Updated successfully.");
                    } else {
                        System.out.println("[ERROR] Selected record is not a International Exchange Student.");
                    }

                } else if (sub.equals("3")) {
                    if (target instanceof TeachingAssistant ta) {
                        System.out.print("New Monthly Stipend: ");
                        ta.setMonthlyStipend(Double.parseDouble(scanner.nextLine()));
                        System.out.println("Updated successfully.");
                    } else {
                        System.out.println("[ERROR] Selected record is not a Teaching Assistant.");

                    }
                }
            } else if (choice.equals("0")) {
                running = false;
                System.out.println("Shutting down University System...");
            } else {
                System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }

    private UniversityEntity selectEntity() {
        System.out.print("Enter Record Index (0 to " + (database.size() - 1) + "): ");
        int idx = Integer.parseInt(scanner.nextLine());
        if (idx < 0 || idx >= database.size()) {
            System.out.println("[ERROR] Invalid index.");
            return null;
        }
        return database.get(idx);
    }
}