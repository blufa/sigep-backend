package gn.departement.sigep.content.domain;

/** Un paragraphe narratif éditable du site vitrine (ex. l'historique du service sur la page À
 * propos) — une ligne par {@link PageKey} et par tenant, créée/mise à jour en une seule opération
 * d'upsert (voir {@code SitePageUseCases#upsert}), jamais supprimée individuellement. */
public record SitePage(Long id, Long tenantId, PageKey pageKey, String body) {
}
