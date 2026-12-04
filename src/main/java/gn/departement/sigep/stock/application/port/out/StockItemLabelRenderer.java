package gn.departement.sigep.stock.application.port.out;

import java.util.List;

public interface StockItemLabelRenderer {

    /** Étiquette unique, petit format carré — à imprimer et coller sur l'étagère/le bac de l'article. */
    byte[] renderSingle(StockItemLabelView view, OrganizationLogo logo);

    /** Planche A4 de plusieurs étiquettes (grille), pour imprimer tout le référentiel d'un coup. */
    byte[] renderSheet(List<StockItemLabelView> views, OrganizationLogo logo);

    /** @param qrContent lien permanent vers l'article (ouvre l'appli sur un mouvement pré-rempli,
     * voir {@code StockItemService#generateLabelPdf}) — contrairement au QR du bon de livraison,
     * ce n'est pas un jeton à usage limité : l'étiquette reste valable tant que l'article existe.
     * @param serviceName nom du service affiché en en-tête d'étiquette (voir
     * {@code TenantSettingsUseCases}) — {@code null} tant que le tenant ne l'a pas configuré. */
    record StockItemLabelView(Long itemId, String name, String category, String unit, String qrContent, String serviceName) {
    }

    /** Logo du tenant (optionnel), identique pour toutes les étiquettes d'une même planche. */
    record OrganizationLogo(byte[] content, String contentType) {

        public static final OrganizationLogo NONE = new OrganizationLogo(null, null);

        public boolean isPresent() {
            return content != null && content.length > 0;
        }
    }
}
