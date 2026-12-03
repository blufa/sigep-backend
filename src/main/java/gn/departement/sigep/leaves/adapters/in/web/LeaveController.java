package gn.departement.sigep.leaves.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.leaves.adapters.in.web.dto.CreateLeaveRequest;
import gn.departement.sigep.leaves.adapters.in.web.dto.LeaveResponse;
import gn.departement.sigep.leaves.application.port.in.LeaveUseCases;
import gn.departement.sigep.leaves.domain.LeaveStatus;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveUseCases useCases;

    public LeaveController(LeaveUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<LeaveResponse> list(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) LeaveStatus status,
            Pageable pageable) {
        PageResponse<LeaveUseCases.LeaveView> page = useCases.list(employeeId, status, pageable);
        return new PageResponse<>(
                page.items().stream().map(LeaveResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveResponse create(@Valid @RequestBody CreateLeaveRequest request) {
        return LeaveResponse.from(useCases.create(
                new LeaveUseCases.CreateLeaveCommand(request.employeeId(), request.startDate(), request.endDate(), request.reason())));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveResponse approve(@PathVariable Long id) {
        return LeaveResponse.from(useCases.approve(id));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveResponse reject(@PathVariable Long id) {
        return LeaveResponse.from(useCases.reject(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void cancel(@PathVariable Long id) {
        useCases.cancel(id);
    }
}
