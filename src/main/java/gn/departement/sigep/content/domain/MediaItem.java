package gn.departement.sigep.content.domain;

/** Un élément de la galerie multimédia. Pour {@code type == PHOTO}, {@code assetId} référence
 * {@link ContentAsset} ; pour {@code type == VIDEO}, {@code videoUrl} pointe vers une vidéo
 * externe (YouTube, etc.) — les deux champs sont mutuellement exclusifs selon le type. */
public record MediaItem(
        Long id, Long tenantId, String title, String category, MediaType type, Long assetId, String videoUrl,
        int sortOrder) {
}
