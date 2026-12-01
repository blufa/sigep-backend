package gn.departement.sigep.minutes.adapters.in.web.dto;

import gn.departement.sigep.minutes.application.port.in.MinutesUseCases;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MinutesResponse(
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
        List<MinutesPointDto> points,
        String divers,
        String signatureSecretaire,
        String signaturePresident,
        Instant createdAt,
        Instant updatedAt
) {

    public static MinutesResponse from(MinutesUseCases.MinutesView v) {
        return new MinutesResponse(
                v.id(), v.meetingId(), v.meetingTitle(), v.numero(), v.date(), v.debut(), v.fin(), v.objet(), v.lieu(),
                v.president(), v.secretaire(), v.presents(), v.absents(),
                v.points().stream().map(MinutesPointDto::from).toList(), v.divers(),
                v.signatureSecretaire(), v.signaturePresident(), v.createdAt(), v.updatedAt());
    }
}
