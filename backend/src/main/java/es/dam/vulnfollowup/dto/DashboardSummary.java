package es.dam.vulnfollowup.dto;

import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;

import java.util.Map;

/** Answer of GET /api/dashboard/summary. */
public record DashboardSummary(long total, Map<Severity, Long> bySeverity, Map<RemediationStatus, Long> byStatus) {
}
