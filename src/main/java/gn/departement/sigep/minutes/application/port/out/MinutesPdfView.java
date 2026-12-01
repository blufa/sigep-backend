package gn.departement.sigep.minutes.application.port.out;

import gn.departement.sigep.minutes.domain.MeetingMinutes;

import java.time.LocalDate;
import java.time.LocalTime;

/** Assemblé par le service avant rendu : le PV, les éléments repris de la réunion associée
 * (objet/date/debut/lieu — jamais ressaisis), et l'identité de l'organisation (tenant courant). */
public record MinutesPdfView(
        MeetingMinutes minutes,
        String objet,
        LocalDate date,
        LocalTime debut,
        String lieu,
        String ministryName,
        String serviceName,
        /** {@code null} si l'organisation n'a pas encore de logo téléversé — le document se rabat
         * alors sur un simple encadré avec les initiales du service. */
        byte[] logoContent,
        String logoContentType
) {
}
