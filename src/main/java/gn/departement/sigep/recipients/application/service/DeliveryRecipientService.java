package gn.departement.sigep.recipients.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.recipients.application.port.in.DeliveryRecipientUseCases;
import gn.departement.sigep.recipients.application.port.out.DeliveryRecipientRepository;
import gn.departement.sigep.recipients.domain.DeliveryRecipient;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class DeliveryRecipientService implements DeliveryRecipientUseCases {

    private final DeliveryRecipientRepository repository;

    public DeliveryRecipientService(DeliveryRecipientRepository repository) {
        this.repository = repository;
    }

    @Override
    public DeliveryRecipient create(CreateDeliveryRecipientCommand command) {
        DeliveryRecipient recipient = new DeliveryRecipient(
                null, TenantContext.get(), command.name(), command.type(), command.location(),
                command.contactName(), command.contactPhone(), true);
        return repository.save(recipient);
    }

    @Override
    public DeliveryRecipient update(Long id, UpdateDeliveryRecipientCommand command) {
        DeliveryRecipient existing = get(id);
        DeliveryRecipient updated = new DeliveryRecipient(
                existing.id(), existing.tenantId(), command.name(), command.type(), command.location(),
                command.contactName(), command.contactPhone(), command.active());
        return repository.save(updated);
    }

    @Override
    public DeliveryRecipient get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Destinataire", id));
    }

    @Override
    public PageResponse<DeliveryRecipient> list(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable));
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }
}
