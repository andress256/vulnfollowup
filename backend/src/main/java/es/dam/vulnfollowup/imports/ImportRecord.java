package es.dam.vulnfollowup.imports;

import java.util.List;

/** One vulnerability entry as it appears in data/vulnerabilities.json. */
public record ImportRecord(
        String identifier,
        String title,
        String description,
        List<String> assets,
        String cvssVersion,
        String cvssVector,
        Double cvssScore,
        String severity,
        String status) {
}
