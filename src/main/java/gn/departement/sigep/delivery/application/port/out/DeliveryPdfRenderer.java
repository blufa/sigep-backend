package gn.departement.sigep.delivery.application.port.out;

import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.DeliveryView;

public interface DeliveryPdfRenderer {

    byte[] render(DeliveryView view, OrganizationLogo logo);

    /** Logo du tenant (optionnel) — mêmes données que {@code BadgeCardRenderer.OrganizationLogo},
     * dupliqué ici pour ne pas faire dépendre le module {@code delivery} du module {@code badges}. */
    record OrganizationLogo(byte[] content, String contentType) {

        public static final OrganizationLogo NONE = new OrganizationLogo(null, null);

        public boolean isPresent() {
            return content != null && content.length > 0;
        }
    }
}
