package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DocumentRequest(
        @NotBlank(message = "Le titre est requis") String title,
        String category,
        @NotNull(message = "Le fichier est requis") Long fileAssetId,
        LocalDate publishedAt
) {
}
