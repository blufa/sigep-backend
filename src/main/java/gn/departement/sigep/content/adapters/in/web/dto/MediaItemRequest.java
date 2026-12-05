package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MediaItemRequest(
        @NotBlank(message = "Le titre est requis") String title,
        String category,
        @NotNull(message = "Le type est requis") MediaType type,
        Long assetId,
        String videoUrl,
        int sortOrder
) {
}
