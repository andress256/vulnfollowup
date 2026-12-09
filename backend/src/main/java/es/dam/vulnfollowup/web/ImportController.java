package es.dam.vulnfollowup.web;

import es.dam.vulnfollowup.imports.ImportJobs;
import es.dam.vulnfollowup.imports.ImportRecord;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Bulk JSON import (ADMIN only, see SecurityConfig). Runs in the background. */
@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final ImportJobs jobs;

    public ImportController(ImportJobs jobs) {
        this.jobs = jobs;
    }

    @PostMapping("/vulnerabilities")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> start(@RequestBody List<ImportRecord> records) {
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("The file contains no records");
        }
        return Map.of("jobId", jobs.submit(records));
    }

    @GetMapping("/{jobId}")
    public ImportJobs.Job status(@PathVariable String jobId) {
        ImportJobs.Job job = jobs.get(jobId);
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown import job");
        }
        return job;
    }
}
