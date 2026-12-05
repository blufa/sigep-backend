package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.ProjectRequest;
import gn.departement.sigep.content.adapters.in.web.dto.ProjectResponse;
import gn.departement.sigep.content.application.port.in.ProjectUseCases;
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
public class ProjectController {

    private final ProjectUseCases useCases;

    public ProjectController(ProjectUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/projects")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProjectResponse> list() {
        return useCases.list().stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/api/public/content/projects")
    public List<ProjectResponse> listPublic() {
        return useCases.listPublic().stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/api/public/content/projects/{id}")
    public ProjectResponse getPublic(@PathVariable Long id) {
        return ProjectResponse.from(useCases.getPublic(id));
    }

    @PostMapping("/api/content/projects")
    @PreAuthorize("hasRole('ADMIN')")
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
        return ProjectResponse.from(useCases.create(new ProjectUseCases.CreateProjectCommand(
                request.title(), request.category(), request.region(), request.status(), request.description(),
                request.beforePhotoAssetId(), request.afterPhotoAssetId(), request.funding(), request.contractor(),
                request.beneficiaries(), request.location(), request.sortOrder())));
    }

    @PutMapping("/api/content/projects/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        return ProjectResponse.from(useCases.update(id, new ProjectUseCases.CreateProjectCommand(
                request.title(), request.category(), request.region(), request.status(), request.description(),
                request.beforePhotoAssetId(), request.afterPhotoAssetId(), request.funding(), request.contractor(),
                request.beneficiaries(), request.location(), request.sortOrder())));
    }

    @DeleteMapping("/api/content/projects/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
