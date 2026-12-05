package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.OrgUnitUseCases;
import gn.departement.sigep.content.application.port.out.OrgUnitRepository;
import gn.departement.sigep.content.domain.OrgUnit;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrgUnitService implements OrgUnitUseCases {

    private final OrgUnitRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public OrgUnitService(OrgUnitRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public OrgUnit create(CreateOrgUnitCommand command) {
        OrgUnit orgUnit = new OrgUnit(
                null, TenantContext.get(), command.name(), command.type(), command.attributions(),
                command.parentId(), command.sortOrder());
        return repository.save(orgUnit);
    }

    @Override
    public OrgUnit update(Long id, CreateOrgUnitCommand command) {
        OrgUnit existing = get(id);
        OrgUnit updated = new OrgUnit(
                existing.id(), existing.tenantId(), command.name(), command.type(), command.attributions(),
                command.parentId(), command.sortOrder());
        return repository.save(updated);
    }

    @Override
    public List<OrgUnit> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<OrgUnit> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private OrgUnit get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Unité d'organisation", id));
    }
}
