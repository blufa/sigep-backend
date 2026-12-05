package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record AttributionRequest(
        int sortOrder,
        @NotBlank(message = "Le titre est requis") String title,
        String description,
        List<String> keyPoints
) {
}
