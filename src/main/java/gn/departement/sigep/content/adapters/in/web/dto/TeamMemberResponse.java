package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.TeamMember;

public record TeamMemberResponse(Long id, String name, String role, Long photoAssetId, String quote, int sortOrder) {

    public static TeamMemberResponse from(TeamMember teamMember) {
        return new TeamMemberResponse(
                teamMember.id(), teamMember.name(), teamMember.role(), teamMember.photoAssetId(),
                teamMember.quote(), teamMember.sortOrder());
    }
}
