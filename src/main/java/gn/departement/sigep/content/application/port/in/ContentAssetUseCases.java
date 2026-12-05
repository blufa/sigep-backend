package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.ContentAsset;

public interface ContentAssetUseCases {

    /** Stocke un fichier (image/PDF) et retourne son identifiant, à référencer depuis les autres
     * entités du module (ex. {@code articleRequest.coverImageAssetId}). */
    ContentAsset upload(byte[] content, String contentType, String filename);

    /** Accès public (sans authentification) — le site vitrine affiche directement les images/PDF
     * via leur identifiant, sans jamais se connecter. */
    ContentAsset get(Long id);
}
