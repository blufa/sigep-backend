package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.AttributionRequest;
import gn.departement.sigep.content.adapters.in.web.dto.AttributionResponse;
import gn.departement.sigep.content.application.port.in.AttributionUseCases;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AttributionController {

    private final AttributionUseCases useCases;

    public AttributionController(AttributionUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/attributions")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AttributionResponse> list() {
        return useCases.list().stream().map(AttributionResponse::from).toList();
    }

    @GetMapping("/api/public/content/attributions")
    public List<AttributionResponse> listPublic() {
        return useCases.listPublic().stream().map(AttributionResponse::from).toList();
    }

    @PostMapping("/api/content/attributions")
    @PreAuthorize("hasRole('ADMIN')")
    public AttributionResponse create(@Valid @RequestBody AttributionRequest request) {
        return AttributionResponse.from(useCases.create(new AttributionUseCases.CreateAttributionCommand(
                request.sortOrder(), request.title(), request.description(), request.keyPoints())));
    }

    @PutMapping("/api/content/attributions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AttributionResponse update(@PathVariable Long id, @Valid @RequestBody AttributionRequest request) {
        return AttributionResponse.from(useCases.update(id, new AttributionUseCases.CreateAttributionCommand(
                request.sortOrder(), request.title(), request.description(), request.keyPoints())));
    }

    @DeleteMapping("/api/content/attributions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
