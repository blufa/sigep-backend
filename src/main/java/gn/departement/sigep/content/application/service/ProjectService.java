package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.ProjectUseCases;
import gn.departement.sigep.content.application.port.out.ProjectRepository;
import gn.departement.sigep.content.domain.Project;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService implements ProjectUseCases {

    private final ProjectRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public ProjectService(ProjectRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public Project create(CreateProjectCommand command) {
        Project project = new Project(
                null, TenantContext.get(), command.title(), command.category(), command.region(), command.status(),
                command.description(), command.beforePhotoAssetId(), command.afterPhotoAssetId(), command.funding(),
                command.contractor(), command.beneficiaries(), command.location(), command.sortOrder());
        return repository.save(project);
    }

    @Override
    public Project update(Long id, CreateProjectCommand command) {
        Project existing = get(id);
        Project updated = new Project(
                existing.id(), existing.tenantId(), command.title(), command.category(), command.region(),
                command.status(), command.description(), command.beforePhotoAssetId(), command.afterPhotoAssetId(),
                command.funding(), command.contractor(), command.beneficiaries(), command.location(),
                command.sortOrder());
        return repository.save(updated);
    }

    @Override
    public List<Project> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<Project> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public Project getPublic(Long id) {
        return publicTenantAccess.call(() -> get(id));
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private Project get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Projet", id));
    }
}
