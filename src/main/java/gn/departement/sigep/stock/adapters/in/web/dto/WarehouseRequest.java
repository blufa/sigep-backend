package gn.departement.sigep.stock.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record WarehouseRequest(
        @NotBlank(message = "Le nom de l'entrepôt est requis") String name,
        String location,
        boolean active,
        List<InitialStockLineRequest> initialStock
) {

    public record InitialStockLineRequest(Long itemId, int quantity) {
    }
}
