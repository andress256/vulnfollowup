package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.dto.AssetDto;
import es.dam.vulnfollowup.dto.AssetRequest;
import es.dam.vulnfollowup.model.Asset;
import es.dam.vulnfollowup.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Reglas de los activos, que son los sistemas de la empresa (servidores, bases de datos, APIs...)
@Service
public class AssetService {

    private final AssetRepository assets;

    public AssetService(AssetRepository assets) {
        this.assets = assets;
    }

    // Todos los activos
    @Transactional(readOnly = true)
    public List<AssetDto> list() {
        return assets.findAll().stream().map(AssetDto::from).toList();
    }

    // Dar de alta un activo nuevo
    @Transactional
    public AssetDto create(AssetRequest req) {
        return AssetDto.from(assets.save(new Asset(req.name(), req.type(), req.owner(), req.environment())));
    }

    // PENDIENTE (AD): editar un activo y poder desactivarlo
}
