package gn.departement.sigep.businesscards.adapters.in.web.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BusinessCardSheetRequest(@NotEmpty(message = "Sélectionnez au moins un employé") List<Long> employeeIds) {
}
