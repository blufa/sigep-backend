package gn.departement.sigep.content.domain;

/** Un responsable/membre de l'équipe affiché sur la page Organisation ("Les responsables") ou pour
 * le "Message du Directeur" de l'Accueil/À propos. {@code photoAssetId} référence {@link
 * ContentAsset} — {@code null} tant qu'aucune photo n'a été téléversée. */
public record TeamMember(Long id, Long tenantId, String name, String role, Long photoAssetId, String quote, int sortOrder) {
}
