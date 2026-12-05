package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.MediaItem;
import gn.departement.sigep.content.domain.MediaType;

public record MediaItemResponse(
        Long id, String title, String category, MediaType type, Long assetId, String videoUrl, int sortOrder) {

    public static MediaItemResponse from(MediaItem mediaItem) {
        return new MediaItemResponse(
                mediaItem.id(), mediaItem.title(), mediaItem.category(), mediaItem.type(), mediaItem.assetId(),
                mediaItem.videoUrl(), mediaItem.sortOrder());
    }
}
