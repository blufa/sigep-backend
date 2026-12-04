package gn.departement.sigep.leaves.adapters.out.persistence;

import gn.departement.sigep.leaves.domain.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

interface LeaveJpaRepository extends JpaRepository<LeaveJpaEntity, Long> {

    Page<LeaveJpaEntity> findByEmployeeId(Long employeeId, Pageable pageable);

    Page<LeaveJpaEntity> findByStatus(LeaveStatus status, Pageable pageable);

    Page<LeaveJpaEntity> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status, Pageable pageable);

    boolean existsByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId, LeaveStatus status, LocalDate startDate, LocalDate endDate);
}
