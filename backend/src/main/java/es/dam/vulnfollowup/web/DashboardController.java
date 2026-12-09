package es.dam.vulnfollowup.web;

import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;
import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** Number of vulnerabilities per severity and per status (all roles can read it). */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    public record Summary(long total, Map<Severity, Long> bySeverity, Map<RemediationStatus, Long> byStatus) {
    }

    private final VulnerabilityRepository vulnerabilities;

    public DashboardController(VulnerabilityRepository vulnerabilities) {
        this.vulnerabilities = vulnerabilities;
    }

    @GetMapping("/summary")
    public Summary summary() {
        // every value is present (0 when there are none) so clients can draw all the bars
        Map<Severity, Long> bySeverity = new LinkedHashMap<>();
        for (Severity s : Severity.values()) bySeverity.put(s, 0L);
        vulnerabilities.countBySeverity().forEach(r -> bySeverity.put((Severity) r[0], (Long) r[1]));

        Map<RemediationStatus, Long> byStatus = new LinkedHashMap<>();
        for (RemediationStatus s : RemediationStatus.values()) byStatus.put(s, 0L);
        vulnerabilities.countByStatus().forEach(r -> byStatus.put((RemediationStatus) r[0], (Long) r[1]));

        long total = bySeverity.values().stream().mapToLong(Long::longValue).sum();
        return new Summary(total, bySeverity, byStatus);
    }
}
