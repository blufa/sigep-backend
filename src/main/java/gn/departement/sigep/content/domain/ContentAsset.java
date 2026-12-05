package gn.departement.sigep.content.domain;

/** Fichier binaire partagé (image ou PDF) référencé par les autres entités du module content (ex.
 * {@code Article.coverImageAssetId}, {@code TeamMember.photoAssetId}) — un seul mécanisme d'upload/
 * de diffusion pour tout le module, plutôt qu'une colonne BYTEA par entité qui en a besoin (même
 * principe que {@code Tenant.logo}, mais mutualisé puisque plusieurs entités en ont besoin ici). */
public record ContentAsset(Long id, Long tenantId, byte[] content, String contentType, String filename) {
}
