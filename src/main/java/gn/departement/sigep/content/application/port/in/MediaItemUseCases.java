package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.MediaItem;
import gn.departement.sigep.content.domain.MediaType;

import java.util.List;

public interface MediaItemUseCases {

    MediaItem create(CreateMediaItemCommand command);

    MediaItem update(Long id, CreateMediaItemCommand command);

    List<MediaItem> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<MediaItem> listPublic();

    void delete(Long id);

    record CreateMediaItemCommand(
            String title, String category, MediaType type, Long assetId, String videoUrl, int sortOrder) {
    }
}
