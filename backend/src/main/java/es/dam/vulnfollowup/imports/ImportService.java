package es.dam.vulnfollowup.imports;

import es.dam.vulnfollowup.model.*;
import es.dam.vulnfollowup.repository.AssetRepository;
import es.dam.vulnfollowup.repository.VulnerabilityRepository;
import es.dam.vulnfollowup.service.CvssValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Transactional import of vulnerabilities.
 *
 * Strategy: validate EVERYTHING first and collect all the errors. Only when the list of errors is
 * empty are the records saved, inside a single transaction. If saving fails unexpectedly the
 * transaction is rolled back as well, so the database is never left half imported.
 */
@Service
public class ImportService {

    private final VulnerabilityRepository vulnerabilities;
    private final AssetRepository assets;
    private final CvssValidator cvssValidator;

    public ImportService(VulnerabilityRepository vulnerabilities, AssetRepository assets,
                         CvssValidator cvssValidator) {
        this.vulnerabilities = vulnerabilities;
        this.assets = assets;
        this.cvssValidator = cvssValidator;
    }

    @Transactional
    public ImportReport importAll(List<ImportRecord> records) {
        Map<String, Asset> assetsByName = assets.findAll().stream()
                .collect(Collectors.toMap(Asset::getName, a -> a, (a, b) -> a));

        List<String> errors = new ArrayList<>();
        List<Vulnerability> toSave = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (int i = 0; i < records.size(); i++) {
            ImportRecord r = records.get(i);
            String where = "#" + (i + 1) + " (" + r.identifier() + "): ";
            try {
                toSave.add(toEntity(r, assetsByName, seen));
            } catch (IllegalArgumentException e) {
                errors.add(where + e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            return ImportReport.failed(records.size(), errors); // nothing saved
        }
        vulnerabilities.saveAll(toSave);
        return ImportReport.ok(records.size());
    }

    private Vulnerability toEntity(ImportRecord r, Map<String, Asset> assetsByName, Set<String> seen) {
        if (r.identifier() == null || r.identifier().isBlank()) {
            throw new IllegalArgumentException("identifier is required");
        }
        if (!seen.add(r.identifier())) {
            throw new IllegalArgumentException("identifier is repeated inside the file");
        }
        if (vulnerabilities.existsByIdentifier(r.identifier())) {
            throw new IllegalArgumentException("identifier already exists in the database");
        }
        if (r.title() == null || r.title().isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (r.cvssScore() == null || r.cvssVersion() == null || r.cvssVector() == null || r.severity() == null) {
            throw new IllegalArgumentException("cvssVersion, cvssVector, cvssScore and severity are required");
        }
        Severity severity;
        try {
            severity = Severity.valueOf(r.severity());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown severity '" + r.severity() + "'");
        }
        cvssValidator.validate(r.cvssVersion(), r.cvssVector(), r.cvssScore(), severity);

        if (r.assets() == null || r.assets().isEmpty()) {
            throw new IllegalArgumentException("at least one asset is required");
        }
        Vulnerability v = new Vulnerability(r.identifier(), r.title(), r.description(), LocalDate.now(),
                r.cvssVersion(), r.cvssVector(), r.cvssScore(), severity);
        for (String name : r.assets()) {
            Asset a = assetsByName.get(name);
            if (a == null) {
                throw new IllegalArgumentException("asset '" + name + "' does not exist");
            }
            v.getAssets().add(a);
        }
        if (r.status() != null) {
            try {
                v.setStatus(RemediationStatus.valueOf(r.status()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("unknown status '" + r.status() + "'");
            }
        }
        return v;
    }
}
