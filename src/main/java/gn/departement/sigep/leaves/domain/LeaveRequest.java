package gn.departement.sigep.leaves.domain;

import java.time.Instant;
import java.time.LocalDate;

public record LeaveRequest(
        Long id,
        Long tenantId,
        Long employeeId,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        LeaveStatus status,
        Instant requestedAt,
        /** {@code null} tant que le DG n'a pas statué (statut {@link LeaveStatus#PENDING}). */
        Instant decidedAt
) {
}
