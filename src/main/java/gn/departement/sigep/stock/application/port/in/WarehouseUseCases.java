package gn.departement.sigep.stock.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.data.domain.Pageable;

public interface WarehouseUseCases {

    Warehouse create(CreateWarehouseCommand command);

    Warehouse update(Long id, UpdateWarehouseCommand command);

    Warehouse get(Long id);

    PageResponse<Warehouse> list(Pageable pageable);

    /** Rejetée (voir {@code BusinessRuleException}) si des mouvements ou bons de livraison
     * référencent cet entrepôt — désactiver (voir {@link #update} avec {@code active=false}) est
     * alors la bonne alternative pour préserver l'historique. */
    void delete(Long id);

    record CreateWarehouseCommand(String name, String location) {
    }

    record UpdateWarehouseCommand(String name, String location, boolean active) {
    }
}
