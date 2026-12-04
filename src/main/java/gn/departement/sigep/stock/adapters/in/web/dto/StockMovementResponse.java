package gn.departement.sigep.stock.adapters.in.web.dto;

import gn.departement.sigep.stock.application.port.in.StockMovementUseCases;
import gn.departement.sigep.stock.domain.MovementDirection;

import java.time.Instant;
import java.time.LocalDate;

public record StockMovementResponse(
        Long id,
        Long warehouseId,
        String warehouseName,
        Long itemId,
        String itemName,
        String itemUnit,
        MovementDirection direction,
        int quantity,
        LocalDate movementDate,
        String reference,
        String note,
        Instant createdAt
) {

    public static StockMovementResponse from(StockMovementUseCases.MovementView view) {
        return new StockMovementResponse(
                view.id(), view.warehouseId(), view.warehouseName(), view.itemId(), view.itemName(), view.itemUnit(),
                view.direction(), view.quantity(), view.movementDate(), view.reference(), view.note(), view.createdAt());
    }
}
