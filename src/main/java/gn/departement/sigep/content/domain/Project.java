package gn.departement.sigep.content.domain;

/** Un projet/réalisation affiché sur le site vitrine. {@code beforePhotoAssetId}/
 * {@code afterPhotoAssetId} référencent {@link ContentAsset} — {@code null} tant qu'aucune photo
 * n'a été téléversée. */
public record Project(
        Long id, Long tenantId, String title, String category, String region, ProjectStatus status,
        String description, Long beforePhotoAssetId, Long afterPhotoAssetId, String funding, String contractor,
        String beneficiaries, String location, int sortOrder) {
}
