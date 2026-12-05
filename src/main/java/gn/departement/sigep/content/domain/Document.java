package gn.departement.sigep.content.domain;

import java.time.LocalDate;

/** Un document PDF publié sur le site vitrine (ex. rapport annuel, texte réglementaire).
 * {@code fileAssetId} référence {@link ContentAsset}. */
public record Document(Long id, Long tenantId, String title, String category, Long fileAssetId, LocalDate publishedAt) {
}
