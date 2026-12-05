package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.ContactSubmission;

import java.util.List;
import java.util.Optional;

public interface ContactSubmissionRepository {

    ContactSubmission save(ContactSubmission contactSubmission);

    Optional<ContactSubmission> findById(Long id);

    List<ContactSubmission> findAllOrderByReceivedAtDesc();

    void deleteById(Long id);
}
