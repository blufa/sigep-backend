package gn.departement.sigep.recipients.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.recipients.adapters.in.web.dto.DeliveryRecipientRequest;
import gn.departement.sigep.recipients.adapters.in.web.dto.DeliveryRecipientResponse;
import gn.departement.sigep.recipients.application.port.in.DeliveryRecipientUseCases;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delivery-recipients")
public class DeliveryRecipientController {

    private final DeliveryRecipientUseCases useCases;

    public DeliveryRecipientController(DeliveryRecipientUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<DeliveryRecipientResponse> list(Pageable pageable) {
        PageResponse<gn.departement.sigep.recipients.domain.DeliveryRecipient> page = useCases.list(pageable);
        return new PageResponse<>(
                page.items().stream().map(DeliveryRecipientResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @GetMapping("/{id}")
    public DeliveryRecipientResponse get(@PathVariable Long id) {
        return DeliveryRecipientResponse.from(useCases.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryRecipientResponse create(@Valid @RequestBody DeliveryRecipientRequest request) {
        return DeliveryRecipientResponse.from(useCases.create(new DeliveryRecipientUseCases.CreateDeliveryRecipientCommand(
                request.name(), request.type(), request.location(), request.contactName(), request.contactPhone())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryRecipientResponse update(@PathVariable Long id, @Valid @RequestBody DeliveryRecipientRequest request) {
        return DeliveryRecipientResponse.from(useCases.update(id, new DeliveryRecipientUseCases.UpdateDeliveryRecipientCommand(
                request.name(), request.type(), request.location(), request.contactName(), request.contactPhone(), request.active())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
