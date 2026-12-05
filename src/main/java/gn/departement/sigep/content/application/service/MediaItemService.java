package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.MediaItemUseCases;
import gn.departement.sigep.content.application.port.out.MediaItemRepository;
import gn.departement.sigep.content.domain.MediaItem;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MediaItemService implements MediaItemUseCases {

    private final MediaItemRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public MediaItemService(MediaItemRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public MediaItem create(CreateMediaItemCommand command) {
        MediaItem mediaItem = new MediaItem(
                null, TenantContext.get(), command.title(), command.category(), command.type(), command.assetId(),
                command.videoUrl(), command.sortOrder());
        return repository.save(mediaItem);
    }

    @Override
    public MediaItem update(Long id, CreateMediaItemCommand command) {
        MediaItem existing = get(id);
        MediaItem updated = new MediaItem(
                existing.id(), existing.tenantId(), command.title(), command.category(), command.type(),
                command.assetId(), command.videoUrl(), command.sortOrder());
        return repository.save(updated);
    }

    @Override
    public List<MediaItem> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<MediaItem> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private MediaItem get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Média", id));
    }
}
