package gn.departement.sigep.stock.domain;

import java.time.Instant;
import java.time.LocalDate;

/** Mouvement d'entrepôt — une réception fournisseur (ENTREE) ou une expédition (SORTIE), hors du
 * circuit formel des bons de livraison avec confirmation (voir module bon de livraison, à venir) :
 * sert pour les corrections de stock et les réceptions fournisseur. */
public record StockMovement(
        Long id,
        Long tenantId,
        Long warehouseId,
        Long itemId,
        MovementDirection direction,
        int quantity,
        LocalDate movementDate,
        /** Référence libre (ex. numéro de bon de commande fournisseur). */
        String reference,
        String note,
        Instant createdAt
) {
}
