package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface KeyFigureJpaRepository extends JpaRepository<KeyFigureJpaEntity, Long> {

    List<KeyFigureJpaEntity> findAllByOrderBySortOrderAsc();
}
