package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.MediaItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface MediaItemMapper {

    MediaItem toDomain(MediaItemJpaEntity entity);

    MediaItemJpaEntity toEntity(MediaItem domain);
}
