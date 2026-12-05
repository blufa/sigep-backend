package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.OrgUnit;

import java.util.List;

public interface OrgUnitUseCases {

    OrgUnit create(CreateOrgUnitCommand command);

    OrgUnit update(Long id, CreateOrgUnitCommand command);

    /** Liste plate triée par {@code sortOrder} — l'arbre se reconstruit côté client depuis
     * {@code parentId}, pas de requête récursive côté serveur. */
    List<OrgUnit> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<OrgUnit> listPublic();

    void delete(Long id);

    record CreateOrgUnitCommand(String name, String type, String attributions, Long parentId, int sortOrder) {
    }
}
