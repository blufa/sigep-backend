package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface MediaItemJpaRepository extends JpaRepository<MediaItemJpaEntity, Long> {

    List<MediaItemJpaEntity> findAllByOrderBySortOrderAsc();
}
