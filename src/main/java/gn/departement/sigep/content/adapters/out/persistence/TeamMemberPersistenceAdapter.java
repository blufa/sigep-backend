package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.TeamMemberRepository;
import gn.departement.sigep.content.domain.TeamMember;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class TeamMemberPersistenceAdapter implements TeamMemberRepository {

    private final TeamMemberJpaRepository jpaRepository;
    private final TeamMemberMapper mapper;

    TeamMemberPersistenceAdapter(TeamMemberJpaRepository jpaRepository, TeamMemberMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public TeamMember save(TeamMember teamMember) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(teamMember)));
    }

    @Override
    public Optional<TeamMember> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<TeamMember> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
