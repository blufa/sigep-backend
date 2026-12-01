package gn.departement.sigep.staff.domain;

import java.time.Instant;

public record Employee(
        Long id,
        Long tenantId,
        String matricule,
        String lastName,
        String firstName,
        String hierarchie,
        Genre genre,
        Long positionId,
        String phone,
        String city,
        String email,
        /** Titre professionnel/académique (ex. "Architecte", "Ingénieur") — distinct du poste/fonction
         * occupé au service (voir {@code positionId}), affiché sur la carte de visite. */
        String profession,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
