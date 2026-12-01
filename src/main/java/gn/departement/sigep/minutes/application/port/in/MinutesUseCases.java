package gn.departement.sigep.minutes.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.minutes.domain.MeetingMinutes;
import gn.departement.sigep.minutes.domain.MinutesPoint;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface MinutesUseCases {

    PageResponse<MeetingMinutes> list(Pageable pageable);

    MeetingMinutes get(Long id);

    MeetingMinutes create(MinutesCommand command);

    MeetingMinutes update(Long id, MinutesCommand command);

    void delete(Long id);

    /** Génère le PV au format PDF (A4) — en-tête ministère/service résolu dynamiquement depuis le
     * tenant courant, jamais de nom d'organisation en dur dans le document. */
    byte[] generatePdf(Long id);

    record MinutesCommand(
            String numero, LocalDate date, LocalTime debut, LocalTime fin,
            String objet, String lieu, String president, String secretaire,
            List<String> presents, List<String> absents, List<MinutesPoint> points,
            String divers, String signatureSecretaire, String signaturePresident) {
    }
}
