package es.dam.vulnfollowup.dto;

import es.dam.vulnfollowup.model.RemediationStatus;
import jakarta.validation.constraints.NotNull;

// Lo que se manda para cambiar el estado de una vulnerabilidad (solo el estado nuevo)
public record StatusRequest(@NotNull RemediationStatus status) {
}
