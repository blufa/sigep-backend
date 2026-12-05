package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface TeamMemberJpaRepository extends JpaRepository<TeamMemberJpaEntity, Long> {

    List<TeamMemberJpaEntity> findAllByOrderBySortOrderAsc();
}
