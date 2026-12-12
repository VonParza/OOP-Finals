package interfaces;

// CAN-DO: earn a monthly stipend.
// Used by: TeachingAssistant.
public interface StipendEarner {
    double getMonthlyStipend();

    boolean setMonthlyStipend(double amount);

    void raiseStipend(double percentage);
}
