package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface ContactSubmissionJpaRepository extends JpaRepository<ContactSubmissionJpaEntity, Long> {

    List<ContactSubmissionJpaEntity> findAllByOrderByReceivedAtDesc();
}
