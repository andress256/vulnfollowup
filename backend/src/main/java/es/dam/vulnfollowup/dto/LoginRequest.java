package es.dam.vulnfollowup.dto;

import jakarta.validation.constraints.NotBlank;

// Usuario y contrasena que se mandan al iniciar sesion
public record LoginRequest(@NotBlank String username, @NotBlank String password) {
}
