package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.OrgUnit;

public record OrgUnitResponse(Long id, String name, String type, String attributions, Long parentId, int sortOrder) {

    public static OrgUnitResponse from(OrgUnit orgUnit) {
        return new OrgUnitResponse(
                orgUnit.id(), orgUnit.name(), orgUnit.type(), orgUnit.attributions(), orgUnit.parentId(),
                orgUnit.sortOrder());
    }
}
