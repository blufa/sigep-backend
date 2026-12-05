package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.TeamMember;

import java.util.List;
import java.util.Optional;

public interface TeamMemberRepository {

    TeamMember save(TeamMember teamMember);

    Optional<TeamMember> findById(Long id);

    List<TeamMember> findAllOrderBySortOrder();

    void deleteById(Long id);
}
