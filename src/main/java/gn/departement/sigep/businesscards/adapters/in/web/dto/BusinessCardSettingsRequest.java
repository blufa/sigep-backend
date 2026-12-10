package gn.departement.sigep.businesscards.adapters.in.web.dto;

public record BusinessCardSettingsRequest(boolean showQrCode, boolean showWatermark, Long customLogoAssetId) {
}
