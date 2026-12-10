package gn.departement.sigep.businesscards.application.port.in;

import gn.departement.sigep.businesscards.application.port.out.BusinessCardView;
import gn.departement.sigep.businesscards.domain.BusinessCardSettings;

import java.util.List;

public interface BusinessCardUseCases {

    BusinessCardView getCardView(Long employeeId);

    byte[] generateCardPdf(Long employeeId);

    byte[] generateSheetPdf(List<Long> employeeIds);

    /** Valeurs par défaut (QR + filigrane affichés, logo = sigle SNIESM) si l'employé n'a jamais
     * personnalisé sa carte. */
    BusinessCardSettings getSettings(Long employeeId);

    BusinessCardSettings updateSettings(Long employeeId, boolean showQrCode, boolean showWatermark, Long customLogoAssetId);
}
