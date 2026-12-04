package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.domain.Warehouse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface WarehouseMapper {

    Warehouse toDomain(WarehouseJpaEntity entity);

    WarehouseJpaEntity toEntity(Warehouse domain);
}
