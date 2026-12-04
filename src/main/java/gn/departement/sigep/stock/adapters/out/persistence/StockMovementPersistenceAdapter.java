package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.application.port.out.StockMovementRepository;
import gn.departement.sigep.stock.domain.MovementDirection;
import gn.departement.sigep.stock.domain.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
class StockMovementPersistenceAdapter implements StockMovementRepository {

    private final StockMovementJpaRepository jpaRepository;
    private final StockMovementMapper mapper;

    StockMovementPersistenceAdapter(StockMovementJpaRepository jpaRepository, StockMovementMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public StockMovement save(StockMovement movement) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(movement)));
    }

    @Override
    public Page<StockMovement> findAll(Long itemId, Long warehouseId, Pageable pageable) {
        Page<StockMovementJpaEntity> page;
        if (itemId != null && warehouseId != null) {
            page = jpaRepository.findByItemIdAndWarehouseId(itemId, warehouseId, pageable);
        } else if (itemId != null) {
            page = jpaRepository.findByItemId(itemId, pageable);
        } else if (warehouseId != null) {
            page = jpaRepository.findByWarehouseId(warehouseId, pageable);
        } else {
            page = jpaRepository.findAll(pageable);
        }
        return page.map(mapper::toDomain);
    }

    @Override
    public int sumQuantity(Long itemId, Long warehouseId, MovementDirection direction) {
        return jpaRepository.sumQuantity(itemId, warehouseId, direction);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
