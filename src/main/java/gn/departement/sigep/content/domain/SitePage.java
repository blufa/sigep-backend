package gn.departement.sigep.content.domain;

/** Un paragraphe narratif éditable du site vitrine (ex. l'historique du service sur la page À
 * propos) — une ligne par {@link PageKey} et par tenant, créée/mise à jour en une seule opération
 * d'upsert (voir {@code SitePageUseCases#upsert}), jamais supprimée individuellement.
 * {@code title} est optionnel — n'est utilisé que par les clés qui affichent un titre éditable
 * (ex. {@code ACCUEIL_HERO}), {@code null} sinon (le titre reste alors fixe côté site vitrine, ex.
 * "Historique et contexte de création"). {@code imageAssetId} référence {@link ContentAsset} —
 * photo illustrative affichée à côté du texte, {@code null} tant qu'aucune image n'a été
 * téléversée. */
public record SitePage(Long id, Long tenantId, PageKey pageKey, String title, String body, Long imageAssetId) {
}
