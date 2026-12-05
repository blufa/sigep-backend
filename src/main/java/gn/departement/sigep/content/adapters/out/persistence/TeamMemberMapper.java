package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.TeamMember;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface TeamMemberMapper {

    TeamMember toDomain(TeamMemberJpaEntity entity);

    TeamMemberJpaEntity toEntity(TeamMember domain);
}
