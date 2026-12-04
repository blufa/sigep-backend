package gn.departement.sigep.recipients.adapters.out.persistence;

import gn.departement.sigep.recipients.domain.DeliveryRecipient;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface DeliveryRecipientMapper {

    DeliveryRecipient toDomain(DeliveryRecipientJpaEntity entity);

    DeliveryRecipientJpaEntity toEntity(DeliveryRecipient domain);
}
