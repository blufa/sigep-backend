package gn.departement.sigep.leaves.application.port.out;

import gn.departement.sigep.leaves.domain.LeaveRequest;
import gn.departement.sigep.leaves.domain.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

public interface LeaveRepository {

    LeaveRequest save(LeaveRequest leave);

    Optional<LeaveRequest> findById(Long id);

    void deleteById(Long id);

    /** @param employeeId filtre optionnel (null = tous les employés du tenant courant).
     * @param status filtre optionnel (null = tous statuts). */
    Page<LeaveRequest> findAll(Long employeeId, LeaveStatus status, Pageable pageable);

    /** Vrai si l'employé a un congé APPROVED couvrant cette date (bornes incluses). */
    boolean existsApprovedForEmployeeOnDate(Long employeeId, LocalDate date);
}
