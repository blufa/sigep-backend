package gn.departement.sigep.minutes.domain;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

/**
 * Procès-verbal d'une réunion — {@code numero, objet, date, lieu} ne sont jamais ressaisis : le
 * numéro est généré à la création (voir {@code MinutesService#create}), et objet/date/lieu sont
 * repris directement de la {@code Meeting} référencée par {@link #meetingId()} (voir
 * {@code MinutesUseCases.MinutesView}) — ce record ne porte donc que ce qui est propre au PV.
 */
public record MeetingMinutes(
        Long id,
        Long tenantId,
        /** Réunion dont ce PV rend compte — un PV ne peut pas exister sans réunion associée. */
        Long meetingId,
        String numero,
        LocalTime fin,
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
