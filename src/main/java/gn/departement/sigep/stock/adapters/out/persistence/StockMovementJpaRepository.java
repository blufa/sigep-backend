package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.domain.MovementDirection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StockMovementJpaRepository extends JpaRepository<StockMovementJpaEntity, Long> {

    Page<StockMovementJpaEntity> findByItemIdAndWarehouseId(Long itemId, Long warehouseId, Pageable pageable);

    Page<StockMovementJpaEntity> findByItemId(Long itemId, Pageable pageable);

    Page<StockMovementJpaEntity> findByWarehouseId(Long warehouseId, Pageable pageable);

    @Query("select coalesce(sum(m.quantity), 0) from StockMovementJpaEntity m "
            + "where m.itemId = :itemId and m.direction = :direction "
            + "and (:warehouseId is null or m.warehouseId = :warehouseId)")
    int sumQuantity(@Param("itemId") Long itemId, @Param("warehouseId") Long warehouseId, @Param("direction") MovementDirection direction);
}
