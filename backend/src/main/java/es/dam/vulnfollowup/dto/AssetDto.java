package es.dam.vulnfollowup.dto;

import es.dam.vulnfollowup.model.Asset;

/** What the API sends for an asset. Keeps the same JSON fields the entity used to produce. */
public record AssetDto(Long id, String name, String type, String owner, String environment, boolean active) {

    public static AssetDto from(Asset a) {
        return new AssetDto(a.getId(), a.getName(), a.getType(), a.getOwner(), a.getEnvironment(), a.isActive());
    }
}
