package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.PageKey;
import gn.departement.sigep.content.domain.SitePage;

import java.util.List;
import java.util.Optional;

public interface SitePageRepository {

    SitePage save(SitePage sitePage);

    Optional<SitePage> findByPageKey(PageKey pageKey);

    List<SitePage> findAll();
}
