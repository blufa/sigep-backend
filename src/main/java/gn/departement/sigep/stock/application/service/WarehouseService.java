package gn.departement.sigep.stock.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.BusinessRuleException;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.stock.application.port.in.StockMovementUseCases;
import gn.departement.sigep.stock.application.port.in.WarehouseUseCases;
import gn.departement.sigep.stock.application.port.out.WarehouseRepository;
import gn.departement.sigep.stock.domain.MovementDirection;
import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WarehouseService implements WarehouseUseCases {

    private final WarehouseRepository repository;
    private final StockMovementUseCases stockMovementUseCases;

    public WarehouseService(WarehouseRepository repository, StockMovementUseCases stockMovementUseCases) {
        this.repository = repository;
        this.stockMovementUseCases = stockMovementUseCases;
    }

    @Override
    public Warehouse create(CreateWarehouseCommand command) {
        Warehouse warehouse = new Warehouse(null, TenantContext.get(), command.name(), command.location(), true);
        Warehouse saved = repository.save(warehouse);

        List<InitialStockLine> initialStock = command.initialStock();
        if (initialStock != null) {
            LocalDate today = LocalDate.now();
            for (InitialStockLine line : initialStock) {
                stockMovementUseCases.create(new StockMovementUseCases.CreateMovementCommand(
                        saved.id(), line.itemId(), MovementDirection.ENTREE, line.quantity(), today,
                        "Stock initial", null));
            }
        }
        return saved;
    }

    @Override
    public Warehouse update(Long id, UpdateWarehouseCommand command) {
        Warehouse existing = get(id);
        Warehouse updated = new Warehouse(existing.id(), existing.tenantId(), command.name(), command.location(), command.active());
        return repository.save(updated);
    }

    @Override
    public Warehouse get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Entrepôt", id));
    }

    @Override
    public PageResponse<Warehouse> list(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable));
    }

    @Override
    public void delete(Long id) {
        get(id);
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("WAREHOUSE_HAS_HISTORY",
                    "Impossible de supprimer cet entrepôt : des mouvements ou bons de livraison lui sont liés. "
                            + "Désactivez-le plutôt depuis sa fiche.",
                    HttpStatus.CONFLICT);
        }
    }
}
