package gn.departement.sigep.delivery.application.port.out;

import gn.departement.sigep.delivery.domain.Delivery;
import gn.departement.sigep.delivery.domain.DeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DeliveryRepository {

    Delivery save(Delivery delivery);

    Optional<Delivery> findById(Long id);

    /** Résout un bon par son jeton de confirmation, filtre tenant Hibernate volontairement
     * ignoré — identique au principe de {@code BadgeRepository#findByQrToken} : le visiteur public
     * (ici le directeur d'école) n'a ni compte ni contexte de tenant. Le jeton (24 octets aléatoires,
     * voir {@code DeliveryService#generateToken}) est l'unique garantie de confidentialité. */
    Optional<Delivery> findByConfirmationToken(String token);

    Page<Delivery> findAll(DeliveryStatus status, Pageable pageable);
}
