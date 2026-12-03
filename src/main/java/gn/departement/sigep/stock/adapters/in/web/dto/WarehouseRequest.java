package gn.departement.sigep.stock.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record WarehouseRequest(
        @NotBlank(message = "Le nom de l'entrepôt est requis") String name,
        String location,
        boolean active
) {
}
