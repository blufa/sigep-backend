package gn.departement.sigep.recipients.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record DeliveryRecipientRequest(
        @NotBlank(message = "Le nom est requis") String name,
        String type,
        String location,
        String contactName,
        String contactPhone,
        boolean active
) {
}
