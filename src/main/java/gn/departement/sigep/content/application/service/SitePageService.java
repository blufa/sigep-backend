package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.content.application.port.in.SitePageUseCases;
import gn.departement.sigep.content.application.port.out.SitePageRepository;
import gn.departement.sigep.content.domain.PageKey;
import gn.departement.sigep.content.domain.SitePage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SitePageService implements SitePageUseCases {

    private final SitePageRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public SitePageService(SitePageRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public SitePage upsert(PageKey pageKey, String title, String body, Long imageAssetId) {
        SitePage existing = repository.findByPageKey(pageKey).orElse(null);
        SitePage toSave = existing != null
                ? new SitePage(existing.id(), existing.tenantId(), pageKey, title, body, imageAssetId)
                : new SitePage(null, TenantContext.get(), pageKey, title, body, imageAssetId);
        return repository.save(toSave);
    }

    @Override
    public List<SitePage> list() {
        return repository.findAll();
    }

    @Override
    public SitePage getPublic(PageKey pageKey) {
        return publicTenantAccess.call(() -> repository.findByPageKey(pageKey).orElse(null));
    }
}
