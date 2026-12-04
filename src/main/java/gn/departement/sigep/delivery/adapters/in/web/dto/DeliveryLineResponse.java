package gn.departement.sigep.delivery.adapters.in.web.dto;

import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.LineView;

public record DeliveryLineResponse(
        Long id,
        Long itemId,
        String itemName,
        String itemUnit,
        int quantityShipped,
        Integer quantityReceived
) {

    public static DeliveryLineResponse from(LineView view) {
        return new DeliveryLineResponse(
                view.id(), view.itemId(), view.itemName(), view.itemUnit(), view.quantityShipped(), view.quantityReceived());
    }
}
