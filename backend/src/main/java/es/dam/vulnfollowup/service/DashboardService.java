package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.dao.DashboardDao;
import es.dam.vulnfollowup.dto.DashboardSummary;
import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/** Number of vulnerabilities per severity and per status. The counting is done by the database (DAO). */
@Service
public class DashboardService {

    private final DashboardDao dashboard;

    public DashboardService(DashboardDao dashboard) {
        this.dashboard = dashboard;
    }

    public DashboardSummary summary() {
        // every value is present (0 when there are none) so clients can draw all the bars
        Map<Severity, Long> bySeverity = new LinkedHashMap<>();
        for (Severity s : Severity.values()) bySeverity.put(s, 0L);
        bySeverity.putAll(dashboard.countBySeverity());

        Map<RemediationStatus, Long> byStatus = new LinkedHashMap<>();
        for (RemediationStatus s : RemediationStatus.values()) byStatus.put(s, 0L);
        byStatus.putAll(dashboard.countByStatus());

        long total = bySeverity.values().stream().mapToLong(Long::longValue).sum();
        return new DashboardSummary(total, bySeverity, byStatus);
    }
}
