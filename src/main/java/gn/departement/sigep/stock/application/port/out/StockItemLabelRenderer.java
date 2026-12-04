package gn.departement.sigep.stock.application.port.out;

import java.util.List;

public interface StockItemLabelRenderer {

    /** Étiquette unique, petit format carré — à imprimer et coller sur l'étagère/le bac de l'article. */
    byte[] renderSingle(StockItemLabelView view);

    /** Planche A4 de plusieurs étiquettes (grille), pour imprimer tout le référentiel d'un coup. */
    byte[] renderSheet(List<StockItemLabelView> views);

    /** @param qrContent lien permanent vers l'article (ouvre l'appli sur un mouvement pré-rempli,
     * voir {@code StockItemService#generateLabelPdf}) — contrairement au QR du bon de livraison,
     * ce n'est pas un jeton à usage limité : l'étiquette reste valable tant que l'article existe. */
    record StockItemLabelView(Long itemId, String name, String category, String unit, String qrContent) {
    }
}
