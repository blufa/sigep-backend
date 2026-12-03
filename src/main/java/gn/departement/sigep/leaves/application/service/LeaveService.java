package gn.departement.sigep.leaves.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.BusinessRuleException;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.leaves.application.port.in.LeaveUseCases;
import gn.departement.sigep.leaves.application.port.out.LeaveRepository;
import gn.departement.sigep.leaves.domain.LeaveRequest;
import gn.departement.sigep.leaves.domain.LeaveStatus;
import gn.departement.sigep.staff.application.port.out.EmployeeRepository;
import gn.departement.sigep.staff.domain.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class LeaveService implements LeaveUseCases {

    private final LeaveRepository repository;
    private final EmployeeRepository employeeRepository;

    public LeaveService(LeaveRepository repository, EmployeeRepository employeeRepository) {
        this.repository = repository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public LeaveView create(CreateLeaveCommand command) {
        if (command.endDate().isBefore(command.startDate())) {
            throw new BusinessRuleException(
                    "LEAVE_INVALID_RANGE", "La date de fin ne peut pas précéder la date de début", HttpStatus.BAD_REQUEST);
        }
        employeeRepository.findById(command.employeeId())
                .orElseThrow(() -> NotFoundException.of("Employé", command.employeeId()));
        LeaveRequest leave = new LeaveRequest(
                null, TenantContext.get(), command.employeeId(), command.startDate(), command.endDate(),
                command.reason(), LeaveStatus.PENDING, Instant.now(), null);
        return toView(repository.save(leave));
    }

    @Override
    public LeaveView approve(Long id) {
        return decide(id, LeaveStatus.APPROVED);
    }

    @Override
    public LeaveView reject(Long id) {
        return decide(id, LeaveStatus.REJECTED);
    }

    private LeaveView decide(Long id, LeaveStatus decision) {
        LeaveRequest existing = getOrThrow(id);
        if (existing.status() != LeaveStatus.PENDING) {
            throw new BusinessRuleException(
                    "LEAVE_ALREADY_DECIDED", "Cette demande de congé a déjà été statuée", HttpStatus.CONFLICT);
        }
        LeaveRequest decided = new LeaveRequest(
                existing.id(), existing.tenantId(), existing.employeeId(), existing.startDate(), existing.endDate(),
                existing.reason(), decision, existing.requestedAt(), Instant.now());
        return toView(repository.save(decided));
    }

    @Override
    public void cancel(Long id) {
        LeaveRequest existing = getOrThrow(id);
        if (existing.status() != LeaveStatus.PENDING) {
            throw new BusinessRuleException(
                    "LEAVE_ALREADY_DECIDED", "Cette demande de congé a déjà été statuée", HttpStatus.CONFLICT);
        }
        repository.deleteById(id);
    }

    @Override
    public PageResponse<LeaveView> list(Long employeeId, LeaveStatus status, Pageable pageable) {
        Page<LeaveRequest> page = repository.findAll(employeeId, status, pageable);
        List<LeaveView> views = page.getContent().stream().map(this::toView).toList();
        return PageResponse.from(page, views);
    }

    @Override
    public boolean isOnApprovedLeave(Long employeeId, LocalDate date) {
        return repository.existsApprovedForEmployeeOnDate(employeeId, date);
    }

    private LeaveRequest getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Demande de congé", id));
    }

    private LeaveView toView(LeaveRequest leave) {
        Employee employee = employeeRepository.findById(leave.employeeId()).orElse(null);
        return new LeaveView(
                leave.id(), leave.employeeId(),
                employee != null ? employee.matricule() : null,
                employee != null ? employee.firstName() + " " + employee.lastName() : "Employé supprimé",
                leave.startDate(), leave.endDate(), leave.reason(), leave.status(), leave.requestedAt(), leave.decidedAt());
    }
}
