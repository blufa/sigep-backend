package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.TeamMemberUseCases;
import gn.departement.sigep.content.application.port.out.TeamMemberRepository;
import gn.departement.sigep.content.domain.TeamMember;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamMemberService implements TeamMemberUseCases {

    private final TeamMemberRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public TeamMemberService(TeamMemberRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public TeamMember create(CreateTeamMemberCommand command) {
        TeamMember teamMember = new TeamMember(
                null, TenantContext.get(), command.name(), command.role(), command.photoAssetId(), command.quote(),
                command.sortOrder());
        return repository.save(teamMember);
    }

    @Override
    public TeamMember update(Long id, CreateTeamMemberCommand command) {
        TeamMember existing = get(id);
        TeamMember updated = new TeamMember(
                existing.id(), existing.tenantId(), command.name(), command.role(), command.photoAssetId(),
                command.quote(), command.sortOrder());
        return repository.save(updated);
    }

    @Override
    public List<TeamMember> list() {
        return repository.findAllOrderBySortOrder();
    }

    @Override
    public List<TeamMember> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderBySortOrder);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private TeamMember get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Membre de l'équipe", id));
    }
}
