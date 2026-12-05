package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.Partner;

public record PartnerResponse(Long id, String name, Long logoAssetId, int sortOrder) {

    public static PartnerResponse from(Partner partner) {
        return new PartnerResponse(partner.id(), partner.name(), partner.logoAssetId(), partner.sortOrder());
    }
}
