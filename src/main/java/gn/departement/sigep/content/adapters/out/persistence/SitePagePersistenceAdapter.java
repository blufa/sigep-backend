package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.SitePageRepository;
import gn.departement.sigep.content.domain.PageKey;
import gn.departement.sigep.content.domain.SitePage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class SitePagePersistenceAdapter implements SitePageRepository {

    private final SitePageJpaRepository jpaRepository;
    private final SitePageMapper mapper;

    SitePagePersistenceAdapter(SitePageJpaRepository jpaRepository, SitePageMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public SitePage save(SitePage sitePage) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(sitePage)));
    }

    @Override
    public Optional<SitePage> findByPageKey(PageKey pageKey) {
        return jpaRepository.findByPageKey(pageKey).map(mapper::toDomain);
    }

    @Override
    public List<SitePage> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }
}
