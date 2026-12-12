package models;

import interfaces.CreditEnrollable;

// INHERITANCE (middle layer): everyone who takes courses FOR CREDIT.
// Legacy had 4 near-identical enrollCourse methods; now there is one, here.
// ExternalAuditor does NOT extend this, because auditors don't earn units.
public abstract class EnrolledLearner extends UniversityEntity implements CreditEnrollable {

    public EnrolledLearner(String id, String fullName) {
        super(id, fullName);
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        // Fixes E7 (empty code) and M4 (0 / negative units).
        if (!isValidCode(courseCode) || !isValidUnits(units)) {
            return;
        }
        // Extra rule per type, e.g. Exchange needs an ACTIVE visa (POLYMORPHISM).
        if (!canEnroll()) {
            return;
        }
        // Fixes E5: same course twice = charged twice.
        if (hasCourse(courseCode)) {
            System.out.println("[ERROR] " + getFullName() + " is already enrolled in " + normalize(courseCode));
            return;
        }
        // Unit cap per type: Undergrad 24, Grad 12, others none (0 = no limit).
        if (getMaxUnits() > 0 && getTotalUnits() + units > getMaxUnits()) {
            System.out.println("[ERROR] Max unit load (" + getMaxUnits() + ") exceeded for " + getFullName());
            return;
        }
        addCourse(courseCode, units);
        System.out.println("[ENROLL] Added " + normalize(courseCode) + " (" + units + "u) to " + getFullName());
    }

    // 0 means "no limit". Children override this.
    protected int getMaxUnits() {
        return 0;
    }

    // true means "no extra rule". Children override this.
    protected boolean canEnroll() {
        return true;
    }
}
