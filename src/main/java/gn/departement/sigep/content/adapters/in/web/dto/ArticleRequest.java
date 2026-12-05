package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record ArticleRequest(
        @NotBlank(message = "Le titre est requis") String title,
        @NotBlank(message = "Le slug est requis") String slug,
        String category,
        String excerpt,
        String body,
        Long coverAssetId,
        LocalDate publishedAt,
        boolean published
) {
}
