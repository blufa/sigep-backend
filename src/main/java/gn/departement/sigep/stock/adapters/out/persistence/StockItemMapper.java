package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.domain.StockItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface StockItemMapper {

    StockItem toDomain(StockItemJpaEntity entity);

    StockItemJpaEntity toEntity(StockItem domain);
}
