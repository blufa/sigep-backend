package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.PageKey;
import gn.departement.sigep.content.domain.SitePage;

public record SitePageResponse(PageKey pageKey, String body, Long imageAssetId) {

    public static SitePageResponse from(SitePage sitePage) {
        return new SitePageResponse(sitePage.pageKey(), sitePage.body(), sitePage.imageAssetId());
    }
}
