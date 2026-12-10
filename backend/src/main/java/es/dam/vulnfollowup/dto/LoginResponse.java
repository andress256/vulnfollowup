package es.dam.vulnfollowup.dto;

// Lo que devolvemos si el login es correcto: el token (como una pulsera de entrada que
// hay que ensenar en cada peticion), el nombre del usuario y su rol
public record LoginResponse(String token, String username, String role) {
}
