package gn.departement.sigep.stock.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.domain.StockItem;
import org.springframework.data.domain.Pageable;

public interface StockItemUseCases {

    StockItem create(CreateStockItemCommand command);

    StockItem update(Long id, UpdateStockItemCommand command);

    StockItem get(Long id);

    PageResponse<StockItem> list(Pageable pageable);

    /** Rejetée (voir {@code BusinessRuleException}) si des mouvements ou bons de livraison
     * référencent cet article — désactiver (voir {@link #update} avec {@code active=false}) est
     * alors la bonne alternative pour préserver l'historique. */
    void delete(Long id);

    record CreateStockItemCommand(String name, String category, String unit, String packageLabel, Integer packageQuantity) {
    }

    record UpdateStockItemCommand(
            String name, String category, String unit, String packageLabel, Integer packageQuantity, boolean active) {
    }
}
