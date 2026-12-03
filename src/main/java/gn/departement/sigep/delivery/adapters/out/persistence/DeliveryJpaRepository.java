package gn.departement.sigep.delivery.adapters.out.persistence;

import gn.departement.sigep.delivery.domain.DeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface DeliveryJpaRepository extends JpaRepository<DeliveryJpaEntity, Long> {

    Optional<DeliveryJpaEntity> findByConfirmationToken(String confirmationToken);

    Page<DeliveryJpaEntity> findByStatus(DeliveryStatus status, Pageable pageable);
}
