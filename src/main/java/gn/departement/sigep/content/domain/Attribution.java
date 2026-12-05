package gn.departement.sigep.content.domain;

import java.util.List;

/** Une attribution (mission institutionnelle) du service, affichée sur la page Missions et
 * attributions et dans la section "nos missions" de l'Accueil. */
public record Attribution(Long id, Long tenantId, int sortOrder, String title, String description, List<String> keyPoints) {
}
