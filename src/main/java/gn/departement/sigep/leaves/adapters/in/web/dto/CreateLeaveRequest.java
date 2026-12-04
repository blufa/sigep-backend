package gn.departement.sigep.leaves.adapters.in.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateLeaveRequest(
        @NotNull(message = "L'employé est requis") Long employeeId,
        @NotNull(message = "La date de début est requise") LocalDate startDate,
        @NotNull(message = "La date de fin est requise") LocalDate endDate,
        String reason
) {
}
