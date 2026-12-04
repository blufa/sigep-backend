package gn.departement.sigep.stock.adapters.in.web.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record StockItemLabelSheetRequest(@NotEmpty(message = "Sélectionnez au moins un article") List<Long> itemIds) {
}
