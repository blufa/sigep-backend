package gn.departement.sigep.stock.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.domain.StockItem;
import gn.departement.sigep.stock.domain.StockItemCategory;
import org.springframework.data.domain.Pageable;

public interface StockItemUseCases {

    StockItem create(CreateStockItemCommand command);

    StockItem update(Long id, UpdateStockItemCommand command);

    StockItem get(Long id);

    PageResponse<StockItem> list(Pageable pageable);

    record CreateStockItemCommand(String name, StockItemCategory category, String unit) {
    }

    record UpdateStockItemCommand(String name, StockItemCategory category, String unit, boolean active) {
    }
}
