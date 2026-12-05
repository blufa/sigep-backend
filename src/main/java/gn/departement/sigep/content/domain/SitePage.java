package gn.departement.sigep.content.domain;

/** Un paragraphe narratif éditable du site vitrine (ex. l'historique du service sur la page À
 * propos) — une ligne par {@link PageKey} et par tenant, créée/mise à jour en une seule opération
 * d'upsert (voir {@code SitePageUseCases#upsert}), jamais supprimée individuellement.
 * {@code imageAssetId} référence {@link ContentAsset} — photo illustrative affichée à côté du
 * texte (ex. photo du bâtiment administratif, de l'équipe sur le terrain), {@code null} tant
 * qu'aucune image n'a été téléversée. */
public record SitePage(Long id, Long tenantId, PageKey pageKey, String body, Long imageAssetId) {
}
