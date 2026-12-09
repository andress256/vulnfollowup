package es.dam.vulnfollowup.imports;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Runs imports in the background (ExecutorService) so the HTTP request returns immediately.
 *
 * Shared resources and how they are protected (PSP):
 *  - jobs: ConcurrentHashMap, written by the worker thread and read by HTTP threads.
 *  - startedImports: AtomicInteger, a counter incremented from several threads (no lost increments).
 *  - importLock: ReentrantLock, only one import may write at a time so two big imports
 *    cannot interleave and produce confusing duplicate-identifier errors.
 */
@Component
public class ImportJobs {

    public enum State { RUNNING, DONE, FAILED }

    public record Job(String id, State state, ImportReport report, String error) {
    }

    private static final Logger log = LoggerFactory.getLogger(ImportJobs.class);

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final AtomicInteger startedImports = new AtomicInteger();
    private final ReentrantLock importLock = new ReentrantLock();
    private final ImportService importService;

    public ImportJobs(ImportService importService) {
        this.importService = importService;
    }

    public String submit(List<ImportRecord> records) {
        String id = UUID.randomUUID().toString();
        jobs.put(id, new Job(id, State.RUNNING, null, null));
        int n = startedImports.incrementAndGet();
        log.info("Import job {} queued (import number {}, {} records)", id, n, records.size());
        executor.submit(() -> run(id, records));
        return id;
    }

    private void run(String id, List<ImportRecord> records) {
        importLock.lock();
        try {
            ImportReport report = importService.importAll(records);
            jobs.put(id, new Job(id, State.DONE, report, null));
            log.info("Import job {} finished: imported={}, rolledBack={}", id, report.imported(), report.rolledBack());
        } catch (Exception e) {
            // An error in a background task must be recorded and reported, never swallowed
            log.error("Import job {} failed", id, e);
            jobs.put(id, new Job(id, State.FAILED, null, "Unexpected error while importing: " + e.getMessage()));
        } finally {
            importLock.unlock();
        }
    }

    public Job get(String id) {
        return jobs.get(id);
    }

    public int startedImports() {
        return startedImports.get();
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
