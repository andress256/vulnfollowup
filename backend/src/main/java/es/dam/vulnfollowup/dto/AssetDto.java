package es.dam.vulnfollowup.dto;

import es.dam.vulnfollowup.model.Asset;

// Lo que mandamos al cliente de cada activo (servidor, base de datos, API...).
// Tiene los mismos campos que antes para que la web y Postman sigan funcionando igual
public record AssetDto(Long id, String name, String type, String owner, String environment, boolean active) {

    // Pasa un activo de la base de datos a este objeto que es el que se envia
    public static AssetDto from(Asset a) {
        return new AssetDto(a.getId(), a.getName(), a.getType(), a.getOwner(), a.getEnvironment(), a.isActive());
    }
}
