package gn.departement.sigep.minutes.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

interface MinutesJpaRepository extends JpaRepository<MinutesJpaEntity, Long> {

    @Query("select count(m) from MinutesJpaEntity m where m.createdAt >= :start and m.createdAt < :end")
    long countByCreatedAtBetween(@Param("start") Instant start, @Param("end") Instant end);
}
