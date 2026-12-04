package gn.departement.sigep.stock.application.port.out;

import gn.departement.sigep.stock.domain.MovementDirection;
import gn.departement.sigep.stock.domain.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StockMovementRepository {

    StockMovement save(StockMovement movement);

    /** @param itemId filtre optionnel (null = tous les articles).
     * @param warehouseId filtre optionnel (null = tous les entrepôts). */
    Page<StockMovement> findAll(Long itemId, Long warehouseId, Pageable pageable);

    /** Somme des quantités pour cet article/direction (et entrepôt si précisé) — base du calcul du
     * stock courant. */
    int sumQuantity(Long itemId, Long warehouseId, MovementDirection direction);

    boolean existsById(Long id);

    void deleteById(Long id);
}
