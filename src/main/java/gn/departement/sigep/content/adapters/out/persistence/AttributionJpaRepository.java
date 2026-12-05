package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface AttributionJpaRepository extends JpaRepository<AttributionJpaEntity, Long> {

    List<AttributionJpaEntity> findAllByOrderBySortOrderAsc();
}
