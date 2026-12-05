package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.AttributionUseCases;
import gn.departement.sigep.content.application.port.out.AttributionRepository;
import gn.departement.sigep.content.domain.Attribution;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttributionService implements AttributionUseCases {

    private final AttributionRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public AttributionService(AttributionRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public Attribution create(CreateAttributionCommand command) {
        Attribution attribution = new Attribution(
                null, TenantContext.get(), command.sortOrder(), command.title(), command.description(), command.keyPoints());
        return repository.save(attribution);
    }

    @Override
    public Attribution update(Long id, CreateAttributionCommand command) {
        Attribution existing = get(id);
        Attribution updated = new Attribution(
                existing.id(), existing.tenantId(), command.sortOrder(), command.title(), command.description(),
                command.keyPoints());
        return repository.save(updated);
    }

    @Override
    public List<Attribution> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<Attribution> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private Attribution get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Attribution", id));
    }
}
