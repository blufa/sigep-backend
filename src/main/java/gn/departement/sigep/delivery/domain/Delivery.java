package gn.departement.sigep.delivery.domain;

import java.time.Instant;
import java.util.List;

public record Delivery(
        Long id,
        Long tenantId,
        Long warehouseId,
        String destinationName,
        String destinationContact,
        String destinationPhone,
        DeliveryStatus status,
        /** Jeton unique et imprévisible porté par le QR du bon — sécurise la confirmation publique
         * sans compte utilisateur (voir {@code DeliveryUseCases#getByToken}/{@code confirm}). */
        String confirmationToken,
        /** Signature manuscrite capturée côté front, encodée en PNG base64 (data URL) — {@code null}
         * tant que non confirmée (même format que les PV de réunion). */
        String signatureReceptionnaire,
        String recipientName,
        String discrepancyNote,
        List<DeliveryLine> lines,
        Instant createdAt,
        Instant confirmedAt
) {
}
