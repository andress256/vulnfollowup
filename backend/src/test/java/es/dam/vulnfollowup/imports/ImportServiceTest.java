package es.dam.vulnfollowup.imports;

import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ImportServiceTest {

    @Autowired ImportService importService;
    @Autowired VulnerabilityRepository vulnerabilities;

    private final JsonMapper mapper = JsonMapper.builder().build();

    @BeforeEach
    void clean() {
        vulnerabilities.deleteAll();
    }

    private List<ImportRecord> load(String file) {
        return List.of(mapper.readValue(Path.of("../data", file).toFile(), ImportRecord[].class));
    }

    @Test
    void validFileImportsAtLeastTwentyVulnerabilities() {
        ImportReport report = importService.importAll(load("vulnerabilities.json"));

        assertFalse(report.rolledBack());
        assertTrue(report.imported() >= 20);
        assertEquals(report.imported(), vulnerabilities.count());
    }

    @Test
    void fileWithErrorsSavesNothingAndReportsEveryProblem() {
        ImportReport report = importService.importAll(load("vulnerabilities-invalid.json"));

        assertTrue(report.rolledBack());
        assertEquals(0, report.imported());
        assertEquals(3, report.errors().size(), report.errors().toString());
        assertEquals(0, vulnerabilities.count(), "rollback must leave the database untouched");
    }

    @Test
    void importingTheSameFileTwiceIsRejected() {
        importService.importAll(load("vulnerabilities.json"));
        ImportReport second = importService.importAll(load("vulnerabilities.json"));

        assertTrue(second.rolledBack());
        assertTrue(second.errors().get(0).contains("already exists"));
    }
}
