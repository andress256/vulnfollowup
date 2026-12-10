package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.dao.DashboardDao;
import es.dam.vulnfollowup.dto.DashboardSummary;
import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

// Prepara los numeros del dashboard. Las cuentas las hace la base de datos (DAO),
// aqui solo las juntamos
@Service
public class DashboardService {

    private final DashboardDao dashboard;

    public DashboardService(DashboardDao dashboard) {
        this.dashboard = dashboard;
    }

    public DashboardSummary summary() {
        // Rellenamos todo con 0 primero para que en la grafica salgan todas las barras,
        // aunque de alguna severidad o estado no haya ninguna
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
