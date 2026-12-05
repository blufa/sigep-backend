package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.ContentAsset;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface ContentAssetMapper {

    ContentAsset toDomain(ContentAssetJpaEntity entity);

    ContentAssetJpaEntity toEntity(ContentAsset domain);
}
