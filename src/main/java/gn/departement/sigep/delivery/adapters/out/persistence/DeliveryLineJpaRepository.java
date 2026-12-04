package gn.departement.sigep.delivery.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface DeliveryLineJpaRepository extends JpaRepository<DeliveryLineJpaEntity, Long> {

    List<DeliveryLineJpaEntity> findByDeliveryId(Long deliveryId);
}
