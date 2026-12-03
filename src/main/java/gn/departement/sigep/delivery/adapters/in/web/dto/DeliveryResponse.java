package gn.departement.sigep.delivery.adapters.in.web.dto;

import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.DeliveryView;
import gn.departement.sigep.delivery.domain.DeliveryStatus;

import java.time.Instant;
import java.util.List;

public record DeliveryResponse(
        Long id,
        Long warehouseId,
        String warehouseName,
        String destinationName,
        String destinationContact,
        String destinationPhone,
        DeliveryStatus status,
        String confirmationToken,
        String publicUrl,
        String signatureReceptionnaire,
        String recipientName,
        String discrepancyNote,
        List<DeliveryLineResponse> lines,
        Instant createdAt,
        Instant confirmedAt
) {

    public static DeliveryResponse from(DeliveryView view) {
        return new DeliveryResponse(
                view.id(), view.warehouseId(), view.warehouseName(), view.destinationName(), view.destinationContact(),
                view.destinationPhone(), view.status(), view.confirmationToken(), view.publicUrl(),
                view.signatureReceptionnaire(), view.recipientName(), view.discrepancyNote(),
                view.lines().stream().map(DeliveryLineResponse::from).toList(), view.createdAt(), view.confirmedAt());
    }
}
