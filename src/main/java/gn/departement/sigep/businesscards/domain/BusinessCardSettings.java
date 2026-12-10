package gn.departement.sigep.businesscards.domain;

/** Personnalisation par employé des éléments visuels de la carte de visite — {@code null}/absent
 * équivaut aux valeurs par défaut (QR code et filigrane affichés, logo = sigle SNIESM). */
public record BusinessCardSettings(
        Long id,
        Long tenantId,
        Long employeeId,
        boolean showQrCode,
        boolean showWatermark,
        /** Référence {@code ContentAsset} (module content) — {@code null} si l'employé garde le
         * sigle SNIESM par défaut. */
        Long customLogoAssetId
) {
}
