package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.ContactSubmission;

import java.time.Instant;

public record ContactSubmissionResponse(
        Long id, String name, String email, String phone, String subject, String message, Instant receivedAt) {

    public static ContactSubmissionResponse from(ContactSubmission contactSubmission) {
        return new ContactSubmissionResponse(
                contactSubmission.id(), contactSubmission.name(), contactSubmission.email(),
                contactSubmission.phone(), contactSubmission.subject(), contactSubmission.message(),
                contactSubmission.receivedAt());
    }
}
