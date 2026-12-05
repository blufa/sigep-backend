package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.KeyFigure;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface KeyFigureMapper {

    KeyFigure toDomain(KeyFigureJpaEntity entity);

    KeyFigureJpaEntity toEntity(KeyFigure domain);
}
