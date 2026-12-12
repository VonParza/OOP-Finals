package interfaces;

// CAN-DO: receive a flat research grant in PHP.
// Used by: GraduateStudent. Split from Discountable because a flat amount
// and a percentage are different things (legacy used one method for both).
public interface ResearchGrantable {
    void applyResearchGrant(double amount);
}
