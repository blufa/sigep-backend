package gn.departement.sigep.minutes.adapters.out.persistence;

import gn.departement.sigep.minutes.domain.MeetingMinutes;
import gn.departement.sigep.minutes.domain.MinutesPoint;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface MinutesMapper {

    MeetingMinutes toDomain(MinutesJpaEntity entity);

    MinutesJpaEntity toEntity(MeetingMinutes domain);

    MinutesPoint toDomain(MinutesPointEmbeddable embeddable);

    MinutesPointEmbeddable toEntity(MinutesPoint domain);
}
