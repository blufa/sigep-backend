package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record TeamMemberRequest(
        @NotBlank(message = "Le nom est requis") String name,
        String role,
        Long photoAssetId,
        String quote,
        int sortOrder
) {
}
