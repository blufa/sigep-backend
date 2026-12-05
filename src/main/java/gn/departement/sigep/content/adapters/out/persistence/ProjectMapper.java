package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.Project;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface ProjectMapper {

    Project toDomain(ProjectJpaEntity entity);

    ProjectJpaEntity toEntity(Project domain);
}
