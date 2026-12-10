package es.dam.vulnfollowup.dao;

import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;

import java.util.Map;

/** Read-only aggregations for the dashboard. */
public interface DashboardDao {

    /** Number of vulnerabilities for each severity that has at least one. */
    Map<Severity, Long> countBySeverity();

    /** Number of vulnerabilities for each remediation status that has at least one. */
    Map<RemediationStatus, Long> countByStatus();
}
