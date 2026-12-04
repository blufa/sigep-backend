package gn.departement.sigep.recipients.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.recipients.domain.DeliveryRecipient;
import org.springframework.data.domain.Pageable;

public interface DeliveryRecipientUseCases {

    DeliveryRecipient create(CreateDeliveryRecipientCommand command);

    DeliveryRecipient update(Long id, UpdateDeliveryRecipientCommand command);

    DeliveryRecipient get(Long id);

    PageResponse<DeliveryRecipient> list(Pageable pageable);

    /** Rejetée (voir {@code BusinessRuleException}) si des bons de livraison lui sont liés —
     * désactiver (voir {@link #update} avec {@code active=false}) est alors la bonne alternative. */
    void delete(Long id);

    record CreateDeliveryRecipientCommand(
            String name, String type, String location, String contactName, String contactPhone) {
    }

    record UpdateDeliveryRecipientCommand(
            String name, String type, String location, String contactName, String contactPhone, boolean active) {
    }
}
