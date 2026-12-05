package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record OrgUnitRequest(
        @NotBlank(message = "Le nom est requis") String name,
        String type,
        String attributions,
        Long parentId,
        int sortOrder
) {
}
