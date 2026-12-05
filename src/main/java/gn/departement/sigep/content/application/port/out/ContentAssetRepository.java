package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.ContentAsset;

import java.util.Optional;

public interface ContentAssetRepository {

    ContentAsset save(ContentAsset asset);

    Optional<ContentAsset> findById(Long id);
}
