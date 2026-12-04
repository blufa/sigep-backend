package gn.departement.sigep.recipients.adapters.in.web.dto;

import gn.departement.sigep.recipients.domain.DeliveryRecipient;

public record DeliveryRecipientResponse(
        Long id,
        String name,
        String type,
        String location,
        String contactName,
        String contactPhone,
        boolean active
) {

    public static DeliveryRecipientResponse from(DeliveryRecipient recipient) {
        return new DeliveryRecipientResponse(
                recipient.id(), recipient.name(), recipient.type(), recipient.location(),
                recipient.contactName(), recipient.contactPhone(), recipient.active());
    }
}
