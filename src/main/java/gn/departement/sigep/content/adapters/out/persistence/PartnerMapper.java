package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.Partner;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface PartnerMapper {

    Partner toDomain(PartnerJpaEntity entity);

    PartnerJpaEntity toEntity(Partner domain);
}
