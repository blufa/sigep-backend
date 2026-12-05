package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.ContentAssetRepository;
import gn.departement.sigep.content.domain.ContentAsset;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class ContentAssetPersistenceAdapter implements ContentAssetRepository {

    private final ContentAssetJpaRepository jpaRepository;
    private final ContentAssetMapper mapper;

    ContentAssetPersistenceAdapter(ContentAssetJpaRepository jpaRepository, ContentAssetMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ContentAsset save(ContentAsset asset) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(asset)));
    }

    @Override
    public Optional<ContentAsset> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }
}
