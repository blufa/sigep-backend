package gn.departement.sigep.stock.domain;

/** Article du référentiel (ex. "Table-banc 2 places", "Manuel CM2 Mathématiques") — le niveau de
 * stock n'est pas porté ici, il se calcule à partir de {@link StockMovement} (voir
 * {@code StockMovementUseCases#currentStock}). */
public record StockItem(
        Long id,
        Long tenantId,
        String name,
        /** Texte libre (ex. "Table-banc", "Manuel scolaire", "Kit") — pas une liste fermée : le
         * client doit pouvoir créer de nouvelles catégories sans modification du code. */
        String category,
        /** Unité de compte de base, dans laquelle le stock est exprimé (ex. "unité", "exemplaire",
         * "table-banc") — une étiquette de comptage, pas une quantité. */
        String unit,
        /** Conditionnement de livraison, s'il y en a un (ex. "carton") — {@code null} si l'article
         * se compte toujours à l'unité, sans emballage groupé. */
        String packageLabel,
        /** Nombre d'unités de base par {@link #packageLabel} (ex. 20 manuels par carton) —
         * {@code null} tant qu'inconnu ou sans objet. Permet de saisir un mouvement de stock en
         * nombre de cartons plutôt qu'en comptant un par un (voir
         * {@code StockMovementUseCases}, conversion faite côté frontend). */
        Integer packageQuantity,
        boolean active
) {
}
