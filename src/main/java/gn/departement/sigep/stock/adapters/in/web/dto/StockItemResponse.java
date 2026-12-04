package gn.departement.sigep.stock.adapters.in.web.dto;

import gn.departement.sigep.stock.domain.StockItem;

public record StockItemResponse(
        Long id,
        String name,
        String category,
        String unit,
        String packageLabel,
        Integer packageQuantity,
        boolean active
) {

    public static StockItemResponse from(StockItem item) {
        return new StockItemResponse(
                item.id(), item.name(), item.category(), item.unit(),
                item.packageLabel(), item.packageQuantity(), item.active());
    }
}
