package es.dam.vulnfollowup.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que hay que mandar para dar de alta un activo.
// Todos son obligatorios y tienen un tamano maximo
public record AssetRequest(@NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 50) String type,
                           @NotBlank @Size(max = 80) String owner, @NotBlank @Size(max = 30) String environment) {
}
