package gn.departement.sigep.content.domain;

/** Un partenaire institutionnel affiché sur l'Accueil. {@code logoAssetId} référence {@link
 * ContentAsset} — {@code null} tant qu'aucun logo n'a été téléversé. */
public record Partner(Long id, Long tenantId, String name, Long logoAssetId, int sortOrder) {
}
