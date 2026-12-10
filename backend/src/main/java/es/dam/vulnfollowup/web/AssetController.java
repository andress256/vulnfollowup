package es.dam.vulnfollowup.web;

import es.dam.vulnfollowup.dto.AssetDto;
import es.dam.vulnfollowup.dto.AssetRequest;
import es.dam.vulnfollowup.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Peticiones de los activos: ver la lista y dar de alta uno nuevo
@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService service;

    public AssetController(AssetService service) {
        this.service = service;
    }

    @GetMapping
    public List<AssetDto> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssetDto create(@Valid @RequestBody AssetRequest req) {
        return service.create(req);
    }

    // PENDIENTE (AD): PUT para editar y PATCH para desactivar un activo
}
