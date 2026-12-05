package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record PartnerRequest(
        @NotBlank(message = "Le nom est requis") String name,
        Long logoAssetId,
        int sortOrder
) {
}
