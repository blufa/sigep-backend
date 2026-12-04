package gn.departement.sigep.delivery.adapters.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record DeliveryRequest(
        @NotNull(message = "L'entrepôt est requis") Long warehouseId,
        @NotBlank(message = "La destination est requise") String destinationName,
        String destinationContact,
        String destinationPhone,
        Integer packageCount,
        @NotEmpty(message = "Au moins une ligne est requise") @Valid List<DeliveryLineRequest> lines
) {
}
