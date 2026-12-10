package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.dto.AssetDto;
import es.dam.vulnfollowup.dto.AssetRequest;
import es.dam.vulnfollowup.model.Asset;
import es.dam.vulnfollowup.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business rules for assets (systems of the company). */
@Service
public class AssetService {

    private final AssetRepository assets;

    public AssetService(AssetRepository assets) {
        this.assets = assets;
    }

    @Transactional(readOnly = true)
    public List<AssetDto> list() {
        return assets.findAll().stream().map(AssetDto::from).toList();
    }

    @Transactional
    public AssetDto create(AssetRequest req) {
        return AssetDto.from(assets.save(new Asset(req.name(), req.type(), req.owner(), req.environment())));
    }

    // TODO(AD): edit and deactivate an asset
}
