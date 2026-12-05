package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.ContactSubmission;

import java.util.List;

public interface ContactSubmissionUseCases {

    /** Accès public (sans authentification) — enregistre un message du formulaire de contact,
     * résout le tenant "public" avant de l'enregistrer. */
    ContactSubmission submit(SubmitContactSubmissionCommand command);

    List<ContactSubmission> list();

    void delete(Long id);

    record SubmitContactSubmissionCommand(String name, String email, String phone, String subject, String message) {
    }
}
