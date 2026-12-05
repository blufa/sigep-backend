package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.PageKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface SitePageJpaRepository extends JpaRepository<SitePageJpaEntity, Long> {

    Optional<SitePageJpaEntity> findByPageKey(PageKey pageKey);
}
