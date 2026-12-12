package interfaces;

// CAN-DO: sit in a course without credit (no units).
// Used by: ExternalAuditor. Fixes the fat-interface problem where the auditor
// was forced to accept a "units" value it never used.
public interface Auditable {
    void auditCourse(String courseCode);
}
