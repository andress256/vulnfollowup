package es.dam.vulnfollowup.dto;

import es.dam.vulnfollowup.model.RemediationStatus;
import jakarta.validation.constraints.NotNull;

/** Body of PATCH /api/vulnerabilities/{id}/status. */
public record StatusRequest(@NotNull RemediationStatus status) {
}
