package gn.departement.sigep.stock.domain;

/** Article du référentiel (ex. "Table-banc 2 places", "Manuel CM2 Mathématiques") — le niveau de
 * stock n'est pas porté ici, il se calcule à partir de {@link StockMovement} (voir
 * {@code StockMovementUseCases#currentStock}). */
public record StockItem(
        Long id,
        Long tenantId,
        String name,
        StockItemCategory category,
        /** Unité de mesure affichée à côté des quantités (ex. "unité", "carton", "kit"). */
        String unit,
        boolean active
) {
}
