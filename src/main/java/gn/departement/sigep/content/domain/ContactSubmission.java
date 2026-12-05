package gn.departement.sigep.content.domain;

import java.time.Instant;

/** Un message reçu via le formulaire de contact du site vitrine. */
public record ContactSubmission(
        Long id, Long tenantId, String name, String email, String phone, String subject, String message,
        Instant receivedAt) {
}
