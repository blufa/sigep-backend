package gn.departement.sigep.stock.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record StockItemRequest(
        @NotBlank(message = "Le nom de l'article est requis") String name,
        @NotBlank(message = "La catégorie est requise") String category,
        String unit,
        String packageLabel,
        Integer packageQuantity,
        boolean active
) {
}
