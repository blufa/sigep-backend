package gn.departement.sigep.minutes.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.minutes.domain.MinutesPoint;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface MinutesUseCases {

    PageResponse<MinutesView> list(Pageable pageable);

    MinutesView get(Long id);

    MinutesView create(MinutesCommand command);

    MinutesView update(Long id, MinutesCommand command);

    void delete(Long id);

    /** Génère le PV au format PDF (A4) — en-tête ministère/service résolu dynamiquement depuis le
     * tenant courant, jamais de nom d'organisation en dur dans le document. */
    byte[] generatePdf(Long id);

    record MinutesCommand(
            Long meetingId, LocalTime fin, String president, String secretaire,
            List<String> presents, List<String> absents, List<MinutesPoint> points,
            String divers, String signatureSecretaire, String signaturePresident) {
    }

    /** Vue enrichie : {@code numero} est généré par le service, {@code objet/date/debut/lieu} sont
     * repris de la {@code Meeting} référencée — jamais ressaisis sur le PV lui-même. */
    record MinutesView(
            Long id,
            Long meetingId,
            String meetingTitle,
            String numero,
            LocalDate date,
            LocalTime debut,
            LocalTime fin,
            String objet,
            String lieu,
            String president,
            String secretaire,
            List<String> presents,
            List<String> absents,
            List<MinutesPoint> points,
            String divers,
            String signatureSecretaire,
            String signaturePresident,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
