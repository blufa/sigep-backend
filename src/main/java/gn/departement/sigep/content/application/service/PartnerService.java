package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.PartnerUseCases;
import gn.departement.sigep.content.application.port.out.PartnerRepository;
import gn.departement.sigep.content.domain.Partner;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PartnerService implements PartnerUseCases {

    private final PartnerRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public PartnerService(PartnerRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public Partner create(CreatePartnerCommand command) {
        Partner partner = new Partner(null, TenantContext.get(), command.name(), command.logoAssetId(), command.sortOrder());
        return repository.save(partner);
    }

    @Override
    public Partner update(Long id, CreatePartnerCommand command) {
        Partner existing = get(id);
        Partner updated = new Partner(existing.id(), existing.tenantId(), command.name(), command.logoAssetId(), command.sortOrder());
        return repository.save(updated);
    }

    @Override
    public List<Partner> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<Partner> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private Partner get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Partenaire", id));
    }
}
