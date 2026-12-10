package es.dam.vulnfollowup.dao;

import es.dam.vulnfollowup.model.*;
import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The rows are written with JPA and read back with the JDBC DAO. */
@SpringBootTest
class JdbcDashboardDaoTest {

    @Autowired DashboardDao dao;
    @Autowired VulnerabilityRepository vulnerabilities;

    @BeforeEach
    @AfterEach
    void clean() {
        vulnerabilities.deleteAll();
    }

    @Test
    void countsVulnerabilitiesBySeverityAndStatus() {
        save("VFU-DAO-1", 9.8, RemediationStatus.OPEN);
        save("VFU-DAO-2", 9.1, RemediationStatus.RESOLVED);
        save("VFU-DAO-3", 5.3, RemediationStatus.OPEN);

        assertEquals(Map.of(Severity.CRITICAL, 2L, Severity.MEDIUM, 1L), dao.countBySeverity());
        assertEquals(Map.of(RemediationStatus.OPEN, 2L, RemediationStatus.RESOLVED, 1L), dao.countByStatus());
    }

    @Test
    void returnsEmptyMapsWhenThereAreNoVulnerabilities() {
        assertTrue(dao.countBySeverity().isEmpty());
        assertTrue(dao.countByStatus().isEmpty());
    }

    private void save(String identifier, double score, RemediationStatus status) {
        Vulnerability v = new Vulnerability(identifier, "DAO test", "synthetic", LocalDate.now(),
                "3.1", "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H", score, Severity.fromScore(score));
        v.setStatus(status);
        vulnerabilities.saveAndFlush(v);
    }
}
