package es.dam.vulnfollowup.repository;

import es.dam.vulnfollowup.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, Long> {
}
