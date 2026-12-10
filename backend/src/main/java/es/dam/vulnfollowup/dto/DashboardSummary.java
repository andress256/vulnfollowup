package es.dam.vulnfollowup.dto;

import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;

import java.util.Map;

// Resumen para el dashboard: el total y cuantas hay de cada severidad y de cada estado
public record DashboardSummary(long total, Map<Severity, Long> bySeverity, Map<RemediationStatus, Long> byStatus) {
}
