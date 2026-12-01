package gn.departement.sigep.minutes.adapters.in.web.dto;

import gn.departement.sigep.minutes.domain.MeetingMinutes;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MinutesResponse(
        Long id,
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
        List<MinutesPointDto> points,
        String divers,
        String signatureSecretaire,
        String signaturePresident,
        Instant createdAt,
        Instant updatedAt
) {

    public static MinutesResponse from(MeetingMinutes m) {
        return new MinutesResponse(
                m.id(), m.numero(), m.date(), m.debut(), m.fin(), m.objet(), m.lieu(), m.president(), m.secretaire(),
                m.presents(), m.absents(), m.points().stream().map(MinutesPointDto::from).toList(), m.divers(),
                m.signatureSecretaire(), m.signaturePresident(), m.createdAt(), m.updatedAt());
    }
}
