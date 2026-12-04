package gn.departement.sigep.delivery.adapters.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ConfirmDeliveryRequest(
        @NotBlank(message = "Le nom du réceptionnaire est requis") String recipientName,
        @NotBlank(message = "La signature est requise") String signatureReceptionnaire,
        @NotEmpty(message = "Les quantités reçues sont requises") @Valid List<ReceivedLineRequest> receivedLines,
        String discrepancyNote
) {
}
