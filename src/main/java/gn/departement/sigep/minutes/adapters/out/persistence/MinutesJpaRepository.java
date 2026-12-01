package gn.departement.sigep.minutes.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface MinutesJpaRepository extends JpaRepository<MinutesJpaEntity, Long> {
}
