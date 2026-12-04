package gn.departement.sigep.recipients.application.port.out;

import gn.departement.sigep.recipients.domain.DeliveryRecipient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DeliveryRecipientRepository {

    DeliveryRecipient save(DeliveryRecipient recipient);

    Optional<DeliveryRecipient> findById(Long id);

    Page<DeliveryRecipient> findAll(Pageable pageable);

    void deleteById(Long id);
}
