package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.TeamMemberRequest;
import gn.departement.sigep.content.adapters.in.web.dto.TeamMemberResponse;
import gn.departement.sigep.content.application.port.in.TeamMemberUseCases;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TeamMemberController {

    private final TeamMemberUseCases useCases;

    public TeamMemberController(TeamMemberUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/team-members")
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeamMemberResponse> list() {
        return useCases.list().stream().map(TeamMemberResponse::from).toList();
    }

    @GetMapping("/api/public/content/team-members")
    public List<TeamMemberResponse> listPublic() {
        return useCases.listPublic().stream().map(TeamMemberResponse::from).toList();
    }

    @PostMapping("/api/content/team-members")
    @PreAuthorize("hasRole('ADMIN')")
    public TeamMemberResponse create(@Valid @RequestBody TeamMemberRequest request) {
        return TeamMemberResponse.from(useCases.create(new TeamMemberUseCases.CreateTeamMemberCommand(
                request.name(), request.role(), request.photoAssetId(), request.quote(), request.sortOrder())));
    }

    @PutMapping("/api/content/team-members/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TeamMemberResponse update(@PathVariable Long id, @Valid @RequestBody TeamMemberRequest request) {
        return TeamMemberResponse.from(useCases.update(id, new TeamMemberUseCases.CreateTeamMemberCommand(
                request.name(), request.role(), request.photoAssetId(), request.quote(), request.sortOrder())));
    }

    @DeleteMapping("/api/content/team-members/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
