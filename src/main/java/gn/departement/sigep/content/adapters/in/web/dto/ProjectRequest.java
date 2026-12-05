package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProjectRequest(
        @NotBlank(message = "Le titre est requis") String title,
        String category,
        String region,
        @NotNull(message = "Le statut est requis") ProjectStatus status,
        String description,
        Long beforePhotoAssetId,
        Long afterPhotoAssetId,
        String funding,
        String contractor,
        String beneficiaries,
        String location,
        int sortOrder
) {
}
