package gn.departement.sigep.recipients.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface DeliveryRecipientJpaRepository extends JpaRepository<DeliveryRecipientJpaEntity, Long> {
}
