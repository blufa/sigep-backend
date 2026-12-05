package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.ContactSubmissionUseCases;
import gn.departement.sigep.content.application.port.out.ContactSubmissionRepository;
import gn.departement.sigep.content.domain.ContactSubmission;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ContactSubmissionService implements ContactSubmissionUseCases {

    private final ContactSubmissionRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public ContactSubmissionService(ContactSubmissionRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public ContactSubmission submit(SubmitContactSubmissionCommand command) {
        return publicTenantAccess.call(() -> {
            ContactSubmission contactSubmission = new ContactSubmission(
                    null, TenantContext.get(), command.name(), command.email(), command.phone(), command.subject(),
                    command.message(), Instant.now());
            return repository.save(contactSubmission);
        });
    }

    @Override
    public List<ContactSubmission> list() {
        return repository.findAllOrderByReceivedAtDesc();
    }

    @Override
    public void delete(Long id) {
        repository.findById(id).orElseThrow(() -> NotFoundException.of("Message de contact", id));
        repository.deleteById(id);
    }
}
