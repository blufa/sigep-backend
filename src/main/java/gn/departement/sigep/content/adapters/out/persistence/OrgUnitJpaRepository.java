package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface OrgUnitJpaRepository extends JpaRepository<OrgUnitJpaEntity, Long> {

    List<OrgUnitJpaEntity> findAllByOrderBySortOrderAsc();
}
