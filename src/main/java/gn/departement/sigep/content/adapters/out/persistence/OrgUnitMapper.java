package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.OrgUnit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface OrgUnitMapper {

    OrgUnit toDomain(OrgUnitJpaEntity entity);

    OrgUnitJpaEntity toEntity(OrgUnit domain);
}
