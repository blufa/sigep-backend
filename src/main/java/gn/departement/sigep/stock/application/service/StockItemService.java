package gn.departement.sigep.stock.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.BusinessRuleException;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.stock.application.port.in.StockItemUseCases;
import gn.departement.sigep.stock.application.port.out.StockItemRepository;
import gn.departement.sigep.stock.domain.StockItem;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class StockItemService implements StockItemUseCases {

    private final StockItemRepository repository;

    public StockItemService(StockItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public StockItem create(CreateStockItemCommand command) {
        StockItem item = new StockItem(
                null, TenantContext.get(), command.name(), command.category(), command.unit(), command.packageLabel(),
                command.packageQuantity(), true);
        return repository.save(item);
    }

    @Override
    public StockItem update(Long id, UpdateStockItemCommand command) {
        StockItem existing = get(id);
        StockItem updated = new StockItem(
                existing.id(), existing.tenantId(), command.name(), command.category(), command.unit(),
                command.packageLabel(), command.packageQuantity(), command.active());
        return repository.save(updated);
    }

    @Override
    public StockItem get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Article", id));
    }

    @Override
    public PageResponse<StockItem> list(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable));
    }

    @Override
    public void delete(Long id) {
        get(id);
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("STOCK_ITEM_HAS_HISTORY",
                    "Impossible de supprimer cet article : des mouvements ou bons de livraison lui sont liés. "
                            + "Désactivez-le plutôt depuis sa fiche.",
                    HttpStatus.CONFLICT);
        }
    }
}
