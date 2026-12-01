package gn.departement.sigep.minutes.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MeetingMinutes(
        Long id,
        Long tenantId,
        String numero,
        LocalDate date,
        LocalTime debut,
        LocalTime fin,
        String objet,
        String lieu,
        String president,
        String secretaire,
        /** Un nom par entrée — pas de lien vers {@code Employee}, le PV peut citer des personnes
         * extérieures (ex. partenaires, invités non enregistrés dans l'effectif). */
        List<String> presents,
        List<String> absents,
        List<MinutesPoint> points,
        String divers,
        /** Signature manuscrite capturée côté front, encodée en PNG base64 (data URL) — {@code null}
         * si non signé. */
        String signatureSecretaire,
        String signaturePresident,
        Instant createdAt,
        Instant updatedAt
) {
}
