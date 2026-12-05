package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.TeamMember;

import java.util.List;

public interface TeamMemberUseCases {

    TeamMember create(CreateTeamMemberCommand command);

    TeamMember update(Long id, CreateTeamMemberCommand command);

    List<TeamMember> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<TeamMember> listPublic();

    void delete(Long id);

    record CreateTeamMemberCommand(String name, String role, Long photoAssetId, String quote, int sortOrder) {
    }
}
