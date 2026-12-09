package es.dam.vulnfollowup.imports;

import java.util.List;

/**
 * Result of an import. If {@code errors} is not empty nothing was saved (full rollback).
 * Each error mentions the position in the file and the identifier so it can be fixed quickly.
 */
public record ImportReport(int total, int imported, boolean rolledBack, List<String> errors) {

    public static ImportReport ok(int total) {
        return new ImportReport(total, total, false, List.of());
    }

    public static ImportReport failed(int total, List<String> errors) {
        return new ImportReport(total, 0, true, errors);
    }
}
