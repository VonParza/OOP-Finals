package interfaces;

// CAN-DO: take courses for credit (units count toward tuition).
// Used by: RegularUndergrad, GraduateStudent, InternationalExchangeStudent, TeachingAssistant.
public interface CreditEnrollable {
    void enrollCourse(String courseCode, int units);
}
