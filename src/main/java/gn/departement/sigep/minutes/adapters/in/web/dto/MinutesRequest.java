package gn.departement.sigep.minutes.adapters.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;

public record MinutesRequest(
        @NotNull(message = "La réunion associée est requise") Long meetingId,
        LocalTime fin,
        String president,
        String secretaire,
        List<String> presents,
        List<String> absents,
        @Valid List<MinutesPointDto> points,
        String divers,
        String signatureSecretaire,
        String signaturePresident
) {
}
