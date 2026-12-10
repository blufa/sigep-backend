package gn.departement.sigep.businesscards.adapters.in.web.dto;

import gn.departement.sigep.businesscards.domain.BusinessCardSettings;

public record BusinessCardSettingsResponse(boolean showQrCode, boolean showWatermark, Long customLogoAssetId) {

    public static BusinessCardSettingsResponse from(BusinessCardSettings settings) {
        return new BusinessCardSettingsResponse(
                settings.showQrCode(), settings.showWatermark(), settings.customLogoAssetId());
    }
}
