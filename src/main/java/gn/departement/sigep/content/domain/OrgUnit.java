package gn.departement.sigep.content.domain;

/** Un nœud de l'organigramme du service — arbre simple via {@code parentId} (reconstruit côté
 * client depuis la liste plate, pas de requête récursive côté serveur), affiché sur la page
 * Organisation. */
public record OrgUnit(Long id, Long tenantId, String name, String type, String attributions, Long parentId, int sortOrder) {
}
