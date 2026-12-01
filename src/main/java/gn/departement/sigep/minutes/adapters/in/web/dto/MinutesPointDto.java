package gn.departement.sigep.minutes.adapters.in.web.dto;

import gn.departement.sigep.minutes.domain.MinutesPoint;
import jakarta.validation.constraints.NotBlank;

public record MinutesPointDto(
        @NotBlank(message = "L'intitulé du point est requis") String titre,
        String discussion,
        String decision
) {

    public static MinutesPointDto from(MinutesPoint point) {
        return new MinutesPointDto(point.titre(), point.discussion(), point.decision());
    }

    public MinutesPoint toDomain() {
        return new MinutesPoint(titre, discussion, decision);
    }
}
