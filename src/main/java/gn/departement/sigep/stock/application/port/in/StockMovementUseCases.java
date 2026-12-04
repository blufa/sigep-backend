package gn.departement.sigep.stock.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.domain.MovementDirection;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;

public interface StockMovementUseCases {

    MovementView create(CreateMovementCommand command);

    /** @param itemId filtre optionnel (null = tous les articles).
     * @param warehouseId filtre optionnel (null = tous les entrepôts). */
    PageResponse<MovementView> list(Long itemId, Long warehouseId, Pageable pageable);

    /** Niveau de stock courant d'un article = somme des entrées moins somme des sorties (toutes
     * origines confondues, y compris les sorties liées à un bon de livraison une fois ce module
     * ajouté).
     * @param warehouseId filtre optionnel (null = tous entrepôts confondus). */
    int currentStock(Long itemId, Long warehouseId);

    /** Supprime un mouvement erroné et recalcule le stock courant d'autant — à utiliser pour
     * corriger une saisie, pas pour annuler une opération réelle (préférer un mouvement inverse
     * dans ce cas, pour garder une trace). */
    void delete(Long id);

    record CreateMovementCommand(
            Long warehouseId, Long itemId, MovementDirection direction, int quantity,
            LocalDate movementDate, String reference, String note) {
    }

    /** Vue enrichie (noms article/entrepôt) pour l'affichage — même choix que
     * {@code MissionUseCases.MissionView}. */
    record MovementView(
            Long id,
            Long warehouseId,
            String warehouseName,
            Long itemId,
            String itemName,
            String itemUnit,
            MovementDirection direction,
            int quantity,
            LocalDate movementDate,
            String reference,
            String note,
            Instant createdAt
    ) {
    }
}
