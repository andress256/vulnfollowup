package es.dam.vulnfollowup;

import es.dam.vulnfollowup.imports.ImportJobs;
import es.dam.vulnfollowup.imports.ImportRecord;
import es.dam.vulnfollowup.model.*;
import es.dam.vulnfollowup.repository.AssetRepository;
import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/** Evidence for the "no lost updates" requirement. */
@SpringBootTest
class ConcurrencyTest {

    @Autowired VulnerabilityRepository vulnerabilities;
    @Autowired AssetRepository assets;
    @Autowired ImportJobs importJobs;

    @BeforeEach
    void clean() {
        vulnerabilities.deleteAll();
    }

    /**
     * Two analysts open the same vulnerability and save at the same time. Without @Version the
     * last write would silently overwrite the first one. With optimistic locking exactly one
     * wins and the other gets an exception (the API answers 409 Conflict).
     */
    @Test
    void twoSimultaneousUpdatesDoNotLoseInformation() throws Exception {
        Asset asset = assets.findAll().get(0);
        Vulnerability v = new Vulnerability("VFU-CONC", "Concurrency demo", "synthetic", LocalDate.now(),
                "3.1", "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H", 9.8, Severity.CRITICAL);
        v.getAssets().add(asset);
        Long id = vulnerabilities.save(v).getId();

        CyclicBarrier bothHaveRead = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Callable<Boolean> analyst1 = () -> update(id, RemediationStatus.PENDING_REMEDIATION, bothHaveRead);
        Callable<Boolean> analyst2 = () -> update(id, RemediationStatus.RESOLVED, bothHaveRead);
        List<Future<Boolean>> results = pool.invokeAll(List.of(analyst1, analyst2));
        pool.shutdown();

        int successes = 0;
        for (Future<Boolean> f : results) {
            if (f.get()) successes++;
        }
        assertEquals(1, successes, "exactly one update must win, the other must be rejected");
        assertEquals(1L, vulnerabilities.findById(id).orElseThrow().getVersion());
    }

    private boolean update(Long id, RemediationStatus status, CyclicBarrier barrier) throws Exception {
        Vulnerability copy = vulnerabilities.findById(id).orElseThrow(); // both read version 0
        barrier.await(5, TimeUnit.SECONDS);
        copy.setStatus(status);
        try {
            vulnerabilities.saveAndFlush(copy);
            return true;
        } catch (ObjectOptimisticLockingFailureException e) {
            return false;
        }
    }

    /** Two imports of the same file at once: the lock serialises them, so only one can succeed. */
    @Test
    void concurrentImportsAreSerialisedAndCounted() throws Exception {
        JsonMapper mapper = JsonMapper.builder().build();
        List<ImportRecord> records = List.of(
                mapper.readValue(Path.of("../data/vulnerabilities.json").toFile(), ImportRecord[].class));
        int before = importJobs.startedImports();

        String a = importJobs.submit(records);
        String b = importJobs.submit(records);
        awaitDone(a);
        awaitDone(b);

        assertEquals(before + 2, importJobs.startedImports());
        long ok = List.of(a, b).stream().filter(j -> !importJobs.get(j).report().rolledBack()).count();
        assertEquals(1, ok, "only one of the two identical imports can succeed");
        assertEquals(records.size(), vulnerabilities.count());
    }

    private void awaitDone(String id) throws InterruptedException {
        for (int i = 0; i < 100 && importJobs.get(id).state() == ImportJobs.State.RUNNING; i++) {
            Thread.sleep(100);
        }
        assertEquals(ImportJobs.State.DONE, importJobs.get(id).state());
    }
}
