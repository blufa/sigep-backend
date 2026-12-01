package gn.departement.sigep.minutes.application.port.out;

import gn.departement.sigep.minutes.domain.MeetingMinutes;

/** Assemblé par le service avant rendu : le PV lui-même + l'identité de l'organisation (tenant
 * courant), jamais de nom/logo figé dans le générateur PDF. */
public record MinutesPdfView(
        MeetingMinutes minutes,
        String ministryName,
        String serviceName,
        /** {@code null} si l'organisation n'a pas encore de logo téléversé — le document se rabat
         * alors sur un simple encadré avec les initiales du service. */
        byte[] logoContent,
        String logoContentType
) {
}
