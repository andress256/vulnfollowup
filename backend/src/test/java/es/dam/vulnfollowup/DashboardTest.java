package es.dam.vulnfollowup;

import es.dam.vulnfollowup.model.Severity;
import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import es.dam.vulnfollowup.dto.DashboardSummary;
import es.dam.vulnfollowup.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DashboardTest {

    @Autowired DashboardService dashboard;
    @Autowired VulnerabilityRepository vulnerabilities;

    @Test
    void summaryContainsEverySeverityAndStatusAndMatchesTheTotal() {
        DashboardSummary s = dashboard.summary();

        assertEquals(Severity.values().length, s.bySeverity().size());
        assertEquals(4, s.byStatus().size());
        assertEquals(vulnerabilities.count(), s.total());
        assertEquals(s.total(), s.byStatus().values().stream().mapToLong(Long::longValue).sum());
    }
}
