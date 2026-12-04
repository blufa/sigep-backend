package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.domain.StockMovement;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface StockMovementMapper {

    StockMovement toDomain(StockMovementJpaEntity entity);

    StockMovementJpaEntity toEntity(StockMovement domain);
}
