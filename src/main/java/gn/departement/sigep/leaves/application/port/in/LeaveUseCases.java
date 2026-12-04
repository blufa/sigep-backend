package gn.departement.sigep.leaves.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.leaves.domain.LeaveStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;

public interface LeaveUseCases {

    /** Crée la demande, toujours au statut {@link LeaveStatus#PENDING} — seul le DG peut ensuite
     * l'approuver ou la refuser (voir {@link #approve}/{@link #reject}). */
    LeaveView create(CreateLeaveCommand command);

    /** Rejetée (voir {@code BusinessRuleException}) si la demande n'est plus en attente. */
    LeaveView approve(Long id);

    /** Rejetée (voir {@code BusinessRuleException}) si la demande n'est plus en attente. */
    LeaveView reject(Long id);

    /** Retire une demande encore en attente — rejetée si elle a déjà été statuée. */
    void cancel(Long id);

    PageResponse<LeaveView> list(Long employeeId, LeaveStatus status, Pageable pageable);

    /** Consommé par le module attendance : un jour couvert par un congé approuvé ne doit pas être
     * compté absent (ni déclencher la notification SMS d'absence) — même rôle que
     * {@code MissionUseCases#isOnMission}. */
    boolean isOnApprovedLeave(Long employeeId, LocalDate date);

    record CreateLeaveCommand(Long employeeId, LocalDate startDate, LocalDate endDate, String reason) {
    }

    /** Vue enrichie (matricule/nom) pour l'affichage — même choix que {@code MissionUseCases.MissionView}. */
    record LeaveView(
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
    }
}
