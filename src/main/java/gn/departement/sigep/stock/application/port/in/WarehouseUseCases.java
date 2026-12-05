package gn.departement.sigep.stock.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WarehouseUseCases {

    Warehouse create(CreateWarehouseCommand command);

    Warehouse update(Long id, UpdateWarehouseCommand command);

    Warehouse get(Long id);

    PageResponse<Warehouse> list(Pageable pageable);

    /** Rejetée (voir {@code BusinessRuleException}) si des mouvements ou bons de livraison
     * référencent cet entrepôt — désactiver (voir {@link #update} avec {@code active=false}) est
     * alors la bonne alternative pour préserver l'historique. */
    void delete(Long id);

    /** @param initialStock stock de départ optionnel — une ligne par article, crée un mouvement
     * d'entrée "Stock initial" pour chacune à la création de l'entrepôt (inventaire de départ, pas
     * besoin de repasser par l'onglet Mouvements juste après). */
    record CreateWarehouseCommand(String name, String location, List<InitialStockLine> initialStock) {
    }

    record InitialStockLine(Long itemId, int quantity) {
    }

    record UpdateWarehouseCommand(String name, String location, boolean active) {
    }
}
