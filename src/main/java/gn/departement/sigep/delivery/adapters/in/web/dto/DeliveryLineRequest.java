package gn.departement.sigep.delivery.adapters.in.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DeliveryLineRequest(
        @NotNull(message = "L'article est requis") Long itemId,
        @Min(value = 1, message = "La quantité doit être positive") int quantityShipped
) {
}
