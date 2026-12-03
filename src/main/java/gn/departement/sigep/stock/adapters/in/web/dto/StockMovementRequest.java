package gn.departement.sigep.stock.adapters.in.web.dto;

import gn.departement.sigep.stock.domain.MovementDirection;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record StockMovementRequest(
        @NotNull(message = "L'entrepôt est requis") Long warehouseId,
        @NotNull(message = "L'article est requis") Long itemId,
        @NotNull(message = "Le sens du mouvement est requis") MovementDirection direction,
        @Min(value = 1, message = "La quantité doit être positive") int quantity,
        @NotNull(message = "La date du mouvement est requise") LocalDate movementDate,
        String reference,
        String note
) {
}
