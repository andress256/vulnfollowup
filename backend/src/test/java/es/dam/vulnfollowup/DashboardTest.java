package es.dam.vulnfollowup;

import es.dam.vulnfollowup.model.Severity;
import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import es.dam.vulnfollowup.web.DashboardController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DashboardTest {

    @Autowired DashboardController dashboard;
    @Autowired VulnerabilityRepository vulnerabilities;

    @Test
    void summaryContainsEverySeverityAndStatusAndMatchesTheTotal() {
        DashboardController.Summary s = dashboard.summary();

        assertEquals(Severity.values().length, s.bySeverity().size());
        assertEquals(4, s.byStatus().size());
        assertEquals(vulnerabilities.count(), s.total());
        assertEquals(s.total(), s.byStatus().values().stream().mapToLong(Long::longValue).sum());
    }
}
