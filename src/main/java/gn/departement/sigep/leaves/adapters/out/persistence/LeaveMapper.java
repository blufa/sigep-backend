package gn.departement.sigep.leaves.adapters.out.persistence;

import gn.departement.sigep.leaves.domain.LeaveRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface LeaveMapper {

    LeaveRequest toDomain(LeaveJpaEntity entity);

    LeaveJpaEntity toEntity(LeaveRequest domain);
}
