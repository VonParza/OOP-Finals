package models;

public class GraduateStudent extends UniversityEntity {
    private String thesisTopic;
    private int totalUnits = 0;
    private double researchGrant = 0.0;
    private boolean cleared = false;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        this.thesisTopic = thesisTopic;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Grad Student " + getFullName() + " (" + getId() + ") | Thesis: " + thesisTopic);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (totalUnits + units > 12) {
            System.out.println("[ERROR] Grad max unit load (12) exceeded for " + getFullName());
            return;
        }
        getCourses().add(courseCode + " (" + units + "u)");
        totalUnits += units;
        System.out.println("[ENROLL] Added grad course " + courseCode + " to " + getFullName());
    }

    @Override
    public void dropCourse(String courseCode) {
        for (int i = 0; i < getCourses().size(); i++) {
            if (getCourses().get(i).startsWith(courseCode)) {
                getCourses().remove(i);
                totalUnits -= 3;
                System.out.println("[DROP] Dropped grad course " + courseCode);
                return;
            }
        }
    }

    @Override
    public double calculateTuitionOrStipend() {
        double ratePerUnit = 2800.0;
        double labAndLibraryFee = 6000.0;
        double gross = (totalUnits * ratePerUnit) + labAndLibraryFee;
        setBalance(gross - researchGrant);
        if (getBalance() < 0)
            setBalance(0);
        return getBalance();
    }

    @Override
    public void applyScholarshipOrGrant(double flatAmount) {
        this.researchGrant = flatAmount;
        System.out.println("[GRANT] Applied research grant of PHP " + flatAmount + " to " + getFullName());
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== GRADUATE RECORD: " + getFullName() + " [" + getId() + "] ===");
        System.out.println("Thesis: " + thesisTopic + " | Units: " + totalUnits);
        System.out.println("Courses: " + getCourses());
        System.out.println("Current Balance: PHP " + getBalance());
    }

    @Override
    public void approveClearance() {
        if (getBalance() <= 0) {
            cleared = true;
            System.out.println("[CLEARANCE] Grad student " + getFullName() + " is CLEARED.");
        } else {
            cleared = false;
            System.out.println("[CLEARANCE] HOLD: Balance remaining PHP " + getBalance());
        }
    }

    @Override
    public String getSummary() {
        return "[GRAD] " + getId() + " - " + getFullName() + " (Thesis: " + thesisTopic + ")";
    }

   @Override 
   public String getGrantPrompt() {
       return "Enter flat research grant in PHP: ";
   }

   public void setThesisTopic(String thesisTopic) {
       this.thesisTopic = thesisTopic;
   }

}