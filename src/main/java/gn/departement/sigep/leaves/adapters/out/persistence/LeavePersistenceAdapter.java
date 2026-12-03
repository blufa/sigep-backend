package gn.departement.sigep.leaves.adapters.out.persistence;

import gn.departement.sigep.leaves.application.port.out.LeaveRepository;
import gn.departement.sigep.leaves.domain.LeaveRequest;
import gn.departement.sigep.leaves.domain.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
class LeavePersistenceAdapter implements LeaveRepository {

    private final LeaveJpaRepository jpaRepository;
    private final LeaveMapper mapper;

    LeavePersistenceAdapter(LeaveJpaRepository jpaRepository, LeaveMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public LeaveRequest save(LeaveRequest leave) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(leave)));
    }

    @Override
    public Optional<LeaveRequest> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Page<LeaveRequest> findAll(Long employeeId, LeaveStatus status, Pageable pageable) {
        Page<LeaveJpaEntity> page;
        if (employeeId != null && status != null) {
            page = jpaRepository.findByEmployeeIdAndStatus(employeeId, status, pageable);
        } else if (employeeId != null) {
            page = jpaRepository.findByEmployeeId(employeeId, pageable);
        } else if (status != null) {
            page = jpaRepository.findByStatus(status, pageable);
        } else {
            page = jpaRepository.findAll(pageable);
        }
        return page.map(mapper::toDomain);
    }

    @Override
    public boolean existsApprovedForEmployeeOnDate(Long employeeId, LocalDate date) {
        return jpaRepository.existsByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                employeeId, LeaveStatus.APPROVED, date, date);
    }
}
