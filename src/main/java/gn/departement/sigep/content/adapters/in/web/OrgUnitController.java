package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.OrgUnitRequest;
import gn.departement.sigep.content.adapters.in.web.dto.OrgUnitResponse;
import gn.departement.sigep.content.application.port.in.OrgUnitUseCases;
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
public class OrgUnitController {

    private final OrgUnitUseCases useCases;

    public OrgUnitController(OrgUnitUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/org-units")
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrgUnitResponse> list() {
        return useCases.list().stream().map(OrgUnitResponse::from).toList();
    }

    @GetMapping("/api/public/content/org-units")
    public List<OrgUnitResponse> listPublic() {
        return useCases.listPublic().stream().map(OrgUnitResponse::from).toList();
    }

    @PostMapping("/api/content/org-units")
    @PreAuthorize("hasRole('ADMIN')")
    public OrgUnitResponse create(@Valid @RequestBody OrgUnitRequest request) {
        return OrgUnitResponse.from(useCases.create(new OrgUnitUseCases.CreateOrgUnitCommand(
                request.name(), request.type(), request.attributions(), request.parentId(), request.sortOrder())));
    }

    @PutMapping("/api/content/org-units/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrgUnitResponse update(@PathVariable Long id, @Valid @RequestBody OrgUnitRequest request) {
        return OrgUnitResponse.from(useCases.update(id, new OrgUnitUseCases.CreateOrgUnitCommand(
                request.name(), request.type(), request.attributions(), request.parentId(), request.sortOrder())));
    }

    @DeleteMapping("/api/content/org-units/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
