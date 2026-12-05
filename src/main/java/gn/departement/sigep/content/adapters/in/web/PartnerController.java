package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.PartnerRequest;
import gn.departement.sigep.content.adapters.in.web.dto.PartnerResponse;
import gn.departement.sigep.content.application.port.in.PartnerUseCases;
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
public class PartnerController {

    private final PartnerUseCases useCases;

    public PartnerController(PartnerUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/partners")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PartnerResponse> list() {
        return useCases.list().stream().map(PartnerResponse::from).toList();
    }

    @GetMapping("/api/public/content/partners")
    public List<PartnerResponse> listPublic() {
        return useCases.listPublic().stream().map(PartnerResponse::from).toList();
    }

    @PostMapping("/api/content/partners")
    @PreAuthorize("hasRole('ADMIN')")
    public PartnerResponse create(@Valid @RequestBody PartnerRequest request) {
        return PartnerResponse.from(useCases.create(new PartnerUseCases.CreatePartnerCommand(
                request.name(), request.logoAssetId(), request.sortOrder())));
    }

    @PutMapping("/api/content/partners/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PartnerResponse update(@PathVariable Long id, @Valid @RequestBody PartnerRequest request) {
        return PartnerResponse.from(useCases.update(id, new PartnerUseCases.CreatePartnerCommand(
                request.name(), request.logoAssetId(), request.sortOrder())));
    }

    @DeleteMapping("/api/content/partners/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
