package gn.departement.sigep.minutes.adapters.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MinutesRequest(
        @NotBlank(message = "Le numéro du PV est requis") String numero,
        @NotNull(message = "La date est requise") LocalDate date,
        @NotNull(message = "L'heure de début est requise") LocalTime debut,
        LocalTime fin,
        @NotBlank(message = "L'objet de la réunion est requis") String objet,
        String lieu,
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
