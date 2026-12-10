package es.dam.vulnfollowup.web;

import es.dam.vulnfollowup.dao.DashboardDao;
import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;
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

    private final DashboardDao dashboard;

    public DashboardController(DashboardDao dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping("/summary")
    public Summary summary() {
        // every value is present (0 when there are none) so clients can draw all the bars
        Map<Severity, Long> bySeverity = new LinkedHashMap<>();
        for (Severity s : Severity.values()) bySeverity.put(s, 0L);
        bySeverity.putAll(dashboard.countBySeverity());

        Map<RemediationStatus, Long> byStatus = new LinkedHashMap<>();
        for (RemediationStatus s : RemediationStatus.values()) byStatus.put(s, 0L);
        byStatus.putAll(dashboard.countByStatus());

        long total = bySeverity.values().stream().mapToLong(Long::longValue).sum();
        return new Summary(total, bySeverity, byStatus);
    }
}
