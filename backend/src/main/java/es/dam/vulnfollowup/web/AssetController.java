package es.dam.vulnfollowup.web;

import es.dam.vulnfollowup.model.Asset;
import es.dam.vulnfollowup.repository.AssetRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    public record AssetRequest(@NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 50) String type,
                               @NotBlank @Size(max = 80) String owner, @NotBlank @Size(max = 30) String environment) {
    }

    private final AssetRepository assets;

    public AssetController(AssetRepository assets) {
        this.assets = assets;
    }

    @GetMapping
    public List<Asset> list() {
        return assets.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Asset create(@Valid @RequestBody AssetRequest req) {
        return assets.save(new Asset(req.name(), req.type(), req.owner(), req.environment()));
    }

    // TODO(AD): PUT to edit and PATCH to deactivate an asset
}
