package gn.departement.sigep.delivery.adapters.in.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReceivedLineRequest(
        @NotNull(message = "La ligne est requise") Long lineId,
        @Min(value = 0, message = "La quantité reçue ne peut pas être négative") int quantityReceived
) {
}
