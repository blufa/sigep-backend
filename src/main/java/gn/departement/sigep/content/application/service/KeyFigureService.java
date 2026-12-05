package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.KeyFigureUseCases;
import gn.departement.sigep.content.application.port.out.KeyFigureRepository;
import gn.departement.sigep.content.domain.KeyFigure;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeyFigureService implements KeyFigureUseCases {

    private final KeyFigureRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public KeyFigureService(KeyFigureRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public KeyFigure create(CreateKeyFigureCommand command) {
        KeyFigure keyFigure = new KeyFigure(null, TenantContext.get(), command.label(), command.value(), command.sortOrder());
        return repository.save(keyFigure);
    }

    @Override
    public KeyFigure update(Long id, CreateKeyFigureCommand command) {
        KeyFigure existing = get(id);
        KeyFigure updated = new KeyFigure(existing.id(), existing.tenantId(), command.label(), command.value(), command.sortOrder());
        return repository.save(updated);
    }

    @Override
    public List<KeyFigure> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<KeyFigure> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private KeyFigure get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Chiffre clé", id));
    }
}
