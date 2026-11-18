package es.dam.vulnfollowup.model;

/** Qualitative CVSS Base scale (Table 2 of the statement). */
public enum Severity {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    public static Severity fromScore(double score) {
        if (score < 0.0 || score > 10.0) {
            throw new IllegalArgumentException("CVSS score must be between 0.0 and 10.0");
        }
        if (score == 0.0) return NONE;
        if (score < 4.0) return LOW;
        if (score < 7.0) return MEDIUM;
        if (score < 9.0) return HIGH;
        return CRITICAL;
    }
}
