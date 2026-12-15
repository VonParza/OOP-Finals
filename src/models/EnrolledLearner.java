package models;

import interfaces.CreditEnrollable;

public abstract class EnrolledLearner extends UniversityEntity implements CreditEnrollable {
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
