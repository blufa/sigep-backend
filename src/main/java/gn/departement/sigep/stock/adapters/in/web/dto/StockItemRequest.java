package gn.departement.sigep.stock.adapters.in.web.dto;

import gn.departement.sigep.stock.domain.StockItemCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StockItemRequest(
        @NotBlank(message = "Le nom de l'article est requis") String name,
        @NotNull(message = "La catégorie est requise") StockItemCategory category,
        String unit,
        boolean active
) {
}
