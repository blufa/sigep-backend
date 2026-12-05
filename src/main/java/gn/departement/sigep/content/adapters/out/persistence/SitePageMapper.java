package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.SitePage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface SitePageMapper {

    SitePage toDomain(SitePageJpaEntity entity);

    SitePageJpaEntity toEntity(SitePage domain);
}
