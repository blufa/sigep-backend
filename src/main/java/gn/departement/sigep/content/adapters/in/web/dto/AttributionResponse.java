package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.Attribution;

import java.util.List;

public record AttributionResponse(Long id, int sortOrder, String title, String description, List<String> keyPoints) {

    public static AttributionResponse from(Attribution attribution) {
        return new AttributionResponse(
                attribution.id(), attribution.sortOrder(), attribution.title(), attribution.description(), attribution.keyPoints());
    }
}
