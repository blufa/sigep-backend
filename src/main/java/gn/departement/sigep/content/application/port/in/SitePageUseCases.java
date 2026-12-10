package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.PageKey;
import gn.departement.sigep.content.domain.SitePage;

import java.util.List;

public interface SitePageUseCases {

    /** Crée la ligne si elle n'existe pas encore pour ce tenant, la met à jour sinon — une seule
     * ligne par {@link PageKey} et par tenant, pas de notion d'identifiant côté appelant. */
    SitePage upsert(PageKey pageKey, String title, String body, Long imageAssetId);

    /** Toutes les clés déjà renseignées pour le tenant courant (admin). */
    List<SitePage> list();

    /** Accès public (sans authentification) — {@code null} si cette clé n'a jamais été renseignée
     * (le site vitrine affiche alors un texte de repli, pas d'erreur). */
    SitePage getPublic(PageKey pageKey);
}
