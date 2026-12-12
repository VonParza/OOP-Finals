package interfaces;

// CAN-DO: receive a percentage discount (0.20 = 20%).
// Used by: RegularUndergrad, InternationalExchangeStudent, ExternalAuditor.
public interface Discountable {
    void applyDiscount(double rate);
}
