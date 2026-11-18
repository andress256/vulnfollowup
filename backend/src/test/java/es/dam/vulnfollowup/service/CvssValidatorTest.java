package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.model.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CvssValidatorTest {

    private final CvssValidator validator = new CvssValidator();
    private static final String V31 = "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H";

    @Test
    void acceptsCoherentRecord() {
        assertDoesNotThrow(() -> validator.validate("3.1", V31, 9.8, Severity.CRITICAL));
    }

    @Test
    void rejectsVersionVectorMismatch() {
        // declared 4.0 but the vector starts with CVSS:3.1 (example from the statement)
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate("4.0", V31, 9.8, Severity.CRITICAL));
    }

    @Test
    void rejectsSeverityNotMatchingScore() {
        // LOW with a 9.8 score (example from the statement)
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate("3.1", V31, 9.8, Severity.LOW));
    }

    @Test
    void rejectsUnsupportedVersion() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate("2.0", V31, 5.0, Severity.MEDIUM));
    }

    @Test
    void severityBoundaries() {
        assertEquals(Severity.NONE, Severity.fromScore(0.0));
        assertEquals(Severity.LOW, Severity.fromScore(3.9));
        assertEquals(Severity.MEDIUM, Severity.fromScore(4.0));
        assertEquals(Severity.HIGH, Severity.fromScore(7.0));
        assertEquals(Severity.CRITICAL, Severity.fromScore(9.0));
    }
}
