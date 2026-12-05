package gn.departement.sigep.content.domain;

import java.time.LocalDate;

/** Une actualité du site vitrine. {@code coverAssetId} référence {@link ContentAsset} —
 * {@code null} tant qu'aucune image de couverture n'a été téléversée. {@code slug} est unique par
 * tenant, utilisé pour l'URL de la page détail. */
public record Article(
        Long id, Long tenantId, String title, String slug, String category, String excerpt, String body,
        Long coverAssetId, LocalDate publishedAt, boolean published) {
}
