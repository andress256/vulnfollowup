package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.model.Severity;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Checks that CVSS version, vector, score and severity are coherent.
 * It does NOT compute the score from the vector (the statement does not require it).
 */
@Component
public class CvssValidator {

    private static final Set<String> SUPPORTED_VERSIONS = Set.of("3.1", "4.0");

    public void validate(String version, String vector, double score, Severity severity) {
        if (version == null || !SUPPORTED_VERSIONS.contains(version)) {
            throw new IllegalArgumentException("Unsupported CVSS version: " + version);
        }
        String expectedPrefix = "CVSS:" + version + "/";
        if (vector == null || !vector.startsWith(expectedPrefix)) {
            throw new IllegalArgumentException(
                    "Vector must start with '" + expectedPrefix + "' for CVSS " + version);
        }
        // TODO(AD): validate every metric (AV, AC, PR, UI, S, C, I, A) against the allowed values
        Severity expected = Severity.fromScore(score);
        if (severity != expected) {
            throw new IllegalArgumentException(
                    "Severity " + severity + " does not match score " + score + " (expected " + expected + ")");
        }
    }
}
