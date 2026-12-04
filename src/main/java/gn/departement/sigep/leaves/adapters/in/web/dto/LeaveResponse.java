package gn.departement.sigep.leaves.adapters.in.web.dto;

import gn.departement.sigep.leaves.application.port.in.LeaveUseCases;
import gn.departement.sigep.leaves.domain.LeaveStatus;

import java.time.Instant;
import java.time.LocalDate;

public record LeaveResponse(
        Long id,
        Long employeeId,
        String matricule,
        String employeeFullName,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        LeaveStatus status,
        Instant requestedAt,
        Instant decidedAt
) {

    public static LeaveResponse from(LeaveUseCases.LeaveView view) {
        return new LeaveResponse(
                view.id(), view.employeeId(), view.matricule(), view.employeeFullName(),
                view.startDate(), view.endDate(), view.reason(), view.status(), view.requestedAt(), view.decidedAt());
    }
}
