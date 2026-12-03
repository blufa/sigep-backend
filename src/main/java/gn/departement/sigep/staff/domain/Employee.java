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
        /** Second numéro (ex. fixe/bureau) — généralement attendu sur une carte de visite en plus
         * du numéro principal. {@code null} si non renseigné. */
        String phone2,
        String city,
        String email,
        /** Titre professionnel/académique (ex. "Architecte", "Ingénieur") — distinct du poste/fonction
         * occupé au service (voir {@code positionId}), affiché sur la carte de visite. */
        String profession,
        /** {@code true} pour les agents que le DG a choisi d'exclure du SMS automatique d'absence
         * (ex. agents de terrain régulièrement hors du bureau, pour qui cette notification n'a pas
         * de sens) — voir {@code AbsenceSmsNotificationScheduler}. */
        boolean absenceSmsExcluded,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
