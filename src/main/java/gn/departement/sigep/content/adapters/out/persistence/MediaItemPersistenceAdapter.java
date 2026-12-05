package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.MediaItemRepository;
import gn.departement.sigep.content.domain.MediaItem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class MediaItemPersistenceAdapter implements MediaItemRepository {

    private final MediaItemJpaRepository jpaRepository;
    private final MediaItemMapper mapper;

    MediaItemPersistenceAdapter(MediaItemJpaRepository jpaRepository, MediaItemMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public MediaItem save(MediaItem mediaItem) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(mediaItem)));
    }

    @Override
    public Optional<MediaItem> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<MediaItem> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
