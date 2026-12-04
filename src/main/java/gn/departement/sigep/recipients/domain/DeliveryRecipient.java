package gn.departement.sigep.recipients.domain;

/** Destinataire habituel d'un bon de livraison (école, Direction Préfectorale de l'Éducation,
 * Direction Communale de l'Éducation…) — référentiel à remplir une fois, pour resélectionner
 * rapidement une destination déjà connue au lieu de retaper son nom à chaque bon. */
public record DeliveryRecipient(
        Long id,
        Long tenantId,
        String name,
        /** Texte libre (ex. "École primaire", "DPE", "DCE") — pas une liste fermée. */
        String type,
        String location,
        String contactName,
        String contactPhone,
        boolean active
) {
}
