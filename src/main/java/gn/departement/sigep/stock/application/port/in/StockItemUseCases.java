package gn.departement.sigep.stock.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.domain.StockItem;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StockItemUseCases {

    StockItem create(CreateStockItemCommand command);

    StockItem update(Long id, UpdateStockItemCommand command);

    StockItem get(Long id);

    PageResponse<StockItem> list(Pageable pageable);

    /** Rejetée (voir {@code BusinessRuleException}) si des mouvements ou bons de livraison
     * référencent cet article — désactiver (voir {@link #update} avec {@code active=false}) est
     * alors la bonne alternative pour préserver l'historique. */
    void delete(Long id);

    /** Étiquette QR permanente de l'article (voir {@code StockItemLabelRenderer}), à imprimer et
     * coller en entrepôt — ouvre le formulaire de mouvement de l'appli pré-rempli avec cet article. */
    byte[] generateLabelPdf(Long id);

    /** Planche de plusieurs étiquettes, pour imprimer tout un lot d'articles d'un coup. */
    byte[] generateLabelSheetPdf(List<Long> ids);

    record CreateStockItemCommand(String name, String category, String unit, String packageLabel, Integer packageQuantity) {
    }

    record UpdateStockItemCommand(
            String name, String category, String unit, String packageLabel, Integer packageQuantity, boolean active) {
    }
}
