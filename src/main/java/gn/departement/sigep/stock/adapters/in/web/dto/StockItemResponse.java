package gn.departement.sigep.stock.adapters.in.web.dto;

import gn.departement.sigep.stock.domain.StockItem;
import gn.departement.sigep.stock.domain.StockItemCategory;

public record StockItemResponse(
        Long id,
        String name,
        StockItemCategory category,
        String unit,
        boolean active
) {

    public static StockItemResponse from(StockItem item) {
        return new StockItemResponse(item.id(), item.name(), item.category(), item.unit(), item.active());
    }
}
