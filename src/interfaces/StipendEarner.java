package interfaces;

public interface StipendEarner {
    double getMonthlyStipend();

    boolean setMonthlyStipend(double amount);

    void raiseStipend(double percentage);
}
