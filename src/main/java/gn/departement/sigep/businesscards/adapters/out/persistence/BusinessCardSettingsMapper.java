package gn.departement.sigep.businesscards.adapters.out.persistence;

import gn.departement.sigep.businesscards.domain.BusinessCardSettings;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface BusinessCardSettingsMapper {

    BusinessCardSettings toDomain(BusinessCardSettingsJpaEntity entity);

    BusinessCardSettingsJpaEntity toEntity(BusinessCardSettings domain);
}
