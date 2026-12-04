package gn.departement.sigep.delivery.adapters.in.web.dto;

import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.DeliveryView;
import gn.departement.sigep.delivery.domain.DeliveryStatus;

import java.time.Instant;
import java.util.List;

public record DeliveryResponse(
        Long id,
        String numero,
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
        int packageCount,
        List<DeliveryLineResponse> lines,
        Instant createdAt,
        Instant confirmedAt
) {

    public static DeliveryResponse from(DeliveryView view) {
        return new DeliveryResponse(
                view.id(), view.numero(), view.warehouseId(), view.warehouseName(), view.destinationName(), view.destinationContact(),
                view.destinationPhone(), view.status(), view.confirmationToken(), view.publicUrl(),
                view.signatureReceptionnaire(), view.recipientName(), view.discrepancyNote(), view.packageCount(),
                view.lines().stream().map(DeliveryLineResponse::from).toList(), view.createdAt(), view.confirmedAt());
    }
}
