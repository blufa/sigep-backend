package gn.departement.sigep.content.adapters.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactSubmissionRequest(
        @NotBlank(message = "Le nom est requis") String name,
        @Email(message = "Email invalide") String email,
        String phone,
        String subject,
        @NotBlank(message = "Le message est requis") String message
) {
}
