package es.dam.vulnfollowup.dto;

/** Answer to a correct login: the token to send in every request, the user and the role. */
public record LoginResponse(String token, String username, String role) {
}
