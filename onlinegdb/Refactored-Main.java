import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        UniversityController controller = new UniversityController();
        controller.run();
    }
}


interface CreditEnrollable {
    void enrollCourse(String courseCode, int units);
}


interface Auditable {
    void auditCourse(String courseCode);
}


interface Discountable {
    void applyDiscount(double rate);
}


interface ResearchGrantable {
    void applyResearchGrant(double amount);
}


interface StipendEarner {
    double getMonthlyStipend();

    boolean setMonthlyStipend(double amount);

    void raiseStipend(double percentage);
}



abstract class UniversityEntity {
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



abstract class EnrolledLearner extends UniversityEntity implements CreditEnrollable {
    public EnrolledLearner(String id, String fullName) {
        super(id, fullName);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (!isValidCode(courseCode) || !isValidUnits(units)) {
            return;
        }
        if (!canEnroll()) {
            return;
        }
        if (hasCourse(courseCode)) {
            System.out.println("[ERROR] " + getFullName() + " is already enrolled in " + normalize(courseCode));
            return;
        }
        if (getMaxUnits() > 0 && getTotalUnits() + units > getMaxUnits()) {
            System.out.println("[ERROR] Max unit load (" + getMaxUnits() + ") exceeded for " + getFullName());
            return;
        }
        addCourse(courseCode, units);
        System.out.println("[ENROLL] Added " + normalize(courseCode) + " (" + units + "u) to " + getFullName());
    }

    protected int getMaxUnits() {
        return 0;
    }

    protected boolean canEnroll() {
        return true;
    }
}



class RegularUndergrad extends EnrolledLearner implements Discountable {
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



class GraduateStudent extends EnrolledLearner implements ResearchGrantable {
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
        return Math.max(0, gross - researchGrant);
    }

    @Override
    public void applyResearchGrant(double amount) {
        if (amount < 0) {
            System.out.println("[ERROR] Research grant cannot be negative.");
            return;
        }
        this.researchGrant = amount;
        System.out.println("[GRANT] Research grant set to " + peso(amount) + " for " + getFullName());
    }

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



class InternationalExchangeStudent extends EnrolledLearner implements Discountable {
    private static final double ADMIN_FEE = 5000.0;
    private static final double SURCHARGE = 7500.0;

    private String homeUniversity;
    private String visaStatus;
    private double discountRate = 0.0;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = homeUniversity;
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

    @Override
    protected boolean canEnroll() {
        if (!visaStatus.equals("ACTIVE")) {
            System.out.println("[ERROR] Cannot enroll " + getFullName() + ". Visa is not ACTIVE.");
            return false;
        }
        return true;
    }

    @Override
    public double calculateTuition() {
        return ADMIN_FEE + (SURCHARGE - (SURCHARGE * discountRate));
    }

    @Override
    public void applyDiscount(double rate) {
        if (rate < 0 || rate > 1) {
            System.out.println("[ERROR] Discount rate must be between 0 and 1 (e.g., 0.20 for 20%).");
            return;
        }
        this.discountRate = rate;
        System.out.println("[GRANT] Applied " + percent(rate) + " partner MOU discount to the surcharge.");
    }

    public boolean setVisaStatus(String visaStatus) {
        if (!isValidVisa(visaStatus)) {
            System.out.println("[ERROR] Visa status must be ACTIVE or EXPIRED. Kept as " + this.visaStatus + ".");
            return false;
        }
        this.visaStatus = visaStatus.trim().toUpperCase();
        return true;
    }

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



class TeachingAssistant extends EnrolledLearner implements StipendEarner {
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



class ExternalAuditor extends UniversityEntity implements Auditable, Discountable {
    private static final double FEE_PER_COURSE = 2000.0;

    private String organization;
    private double discountRate = 0.0;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + getFullName() + " from " + organization);
    }

    @Override
    public void auditCourse(String courseCode) {
        if (!isValidCode(courseCode)) {
            return;
        }
        if (hasCourse(courseCode)) {
            System.out.println("[ERROR] " + getFullName() + " is already auditing " + normalize(courseCode));
            return;
        }
        addCourse(courseCode, 0);
        System.out.println("[AUDIT] Added " + normalize(courseCode) + " to audit list.");
    }

    @Override
    public double calculateTuition() {
        double gross = getCourseCount() * FEE_PER_COURSE;
        return gross - (gross * discountRate);
    }

    @Override
    public void applyDiscount(double rate) {
        if (rate < 0 || rate > 1) {
            System.out.println("[ERROR] Discount rate must be between 0 and 1 (e.g., 0.20 for 20%).");
            return;
        }
        this.discountRate = rate;
        System.out.println("[BILLING] Corporate partner discount of " + percent(rate) + " applied.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + getFullName() + " ===");
        System.out.println("Audited Courses: " + getCourseList());
        System.out.println("Paid: " + peso(getTotalPaid()) + " | Balance: " + getBalanceText());
    }

    @Override
    public String getSummary() {
        return "[AUDITOR] " + getId() + " - " + getFullName() + " (" + organization + ")";
    }
}




class UniversityController {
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

    private void listRecords() {
        for (int i = 0; i < database.size(); i++) {
            UniversityEntity entity = database.get(i);
            System.out.println(i + ": " + entity.getSummary() + " | Balance: "
                    + entity.getBalanceText());
        }
    }

    private void registerPerson() {
        String type = readLine("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ").trim();
        if (!type.equals("1") && !type.equals("2") && !type.equals("3")
                && !type.equals("4") && !type.equals("5")) {
            System.out.println("[ERROR] Unknown type.");
            return;
        }

        String id = readText("Enter ID: ");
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
        if (entity instanceof CreditEnrollable learner) {
            int units = readInt("Units: ");
            learner.enrollCourse(code, units);
        } else if (entity instanceof Auditable auditor) {
            auditor.auditCourse(code);
        }
    }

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
        if (!scanner.hasNextLine()) {
            System.out.println("\n[INFO] No more input. Shutting down University System...");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    private String readText(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("[ERROR] This field cannot be empty.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt).trim());
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt).trim());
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
