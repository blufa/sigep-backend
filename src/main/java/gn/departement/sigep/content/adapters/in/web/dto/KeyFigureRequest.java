package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record KeyFigureRequest(
        @NotBlank(message = "Le libellé est requis") String label,
        @NotBlank(message = "La valeur est requise") String value,
        int sortOrder
) {
}
