package gn.departement.sigep.delivery.adapters.out.persistence;

import gn.departement.sigep.delivery.domain.Delivery;
import gn.departement.sigep.delivery.domain.DeliveryLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** {@code DeliveryJpaEntity} ne porte pas les lignes (voir sa javadoc) : {@link #toDomain} les
 * ignore volontairement, {@code DeliveryPersistenceAdapter} les réassemble ensuite à part. */
@Mapper(componentModel = "spring")
interface DeliveryMapper {

    @Mapping(target = "lines", ignore = true)
    Delivery toDomain(DeliveryJpaEntity entity);

    DeliveryJpaEntity toEntity(Delivery domain);

    DeliveryLine toDomain(DeliveryLineJpaEntity entity);

    DeliveryLineJpaEntity toEntity(DeliveryLine domain);
}
