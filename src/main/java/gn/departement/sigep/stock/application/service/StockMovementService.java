package gn.departement.sigep.stock.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.stock.application.port.in.StockMovementUseCases;
import gn.departement.sigep.stock.application.port.out.StockItemRepository;
import gn.departement.sigep.stock.application.port.out.StockMovementRepository;
import gn.departement.sigep.stock.application.port.out.WarehouseRepository;
import gn.departement.sigep.stock.domain.MovementDirection;
import gn.departement.sigep.stock.domain.StockItem;
import gn.departement.sigep.stock.domain.StockMovement;
import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class StockMovementService implements StockMovementUseCases {

    private final StockMovementRepository repository;
    private final StockItemRepository itemRepository;
    private final WarehouseRepository warehouseRepository;

    public StockMovementService(
            StockMovementRepository repository, StockItemRepository itemRepository, WarehouseRepository warehouseRepository) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    public MovementView create(CreateMovementCommand command) {
        itemRepository.findById(command.itemId()).orElseThrow(() -> NotFoundException.of("Article", command.itemId()));
        warehouseRepository.findById(command.warehouseId())
                .orElseThrow(() -> NotFoundException.of("Entrepôt", command.warehouseId()));
        StockMovement movement = new StockMovement(
                null, TenantContext.get(), command.warehouseId(), command.itemId(), command.direction(), command.quantity(),
                command.movementDate(), command.reference(), command.note(), Instant.now());
        return toView(repository.save(movement));
    }

    @Override
    public PageResponse<MovementView> list(Long itemId, Long warehouseId, Pageable pageable) {
        Page<StockMovement> page = repository.findAll(itemId, warehouseId, pageable);
        List<MovementView> views = page.getContent().stream().map(this::toView).toList();
        return PageResponse.from(page, views);
    }

    @Override
    public int currentStock(Long itemId, Long warehouseId) {
        int entrees = repository.sumQuantity(itemId, warehouseId, MovementDirection.ENTREE);
        int sorties = repository.sumQuantity(itemId, warehouseId, MovementDirection.SORTIE);
        return entrees - sorties;
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw NotFoundException.of("Mouvement", id);
        }
        repository.deleteById(id);
    }

    private MovementView toView(StockMovement movement) {
        StockItem item = itemRepository.findById(movement.itemId()).orElse(null);
        Warehouse warehouse = warehouseRepository.findById(movement.warehouseId()).orElse(null);
        return new MovementView(
                movement.id(), movement.warehouseId(), warehouse != null ? warehouse.name() : "Entrepôt supprimé",
                movement.itemId(), item != null ? item.name() : "Article supprimé", item != null ? item.unit() : null,
                movement.direction(), movement.quantity(), movement.movementDate(), movement.reference(), movement.note(),
                movement.createdAt());
    }
}
