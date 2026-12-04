package gn.departement.sigep.delivery.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.delivery.domain.DeliveryStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface DeliveryUseCases {

    DeliveryView create(CreateDeliveryCommand command);

    DeliveryView get(Long id);

    /** @param status filtre optionnel (null = tous statuts) — utilisé pour le suivi des écarts
     * (filtrer sur {@link DeliveryStatus#ECART_SIGNALE}). */
    PageResponse<DeliveryView> list(DeliveryStatus status, Pageable pageable);

    byte[] generatePdf(Long id);

    /** Accès public (sans authentification) — le directeur d'école résout son bon depuis le jeton
     * porté par le QR, voir {@code PublicDeliveryController}. */
    DeliveryView getByToken(String token);

    /** Rejetée (voir {@code BusinessRuleException}) si déjà confirmée. Passe le statut à
     * {@link DeliveryStatus#CONFIRMEE} si toutes les quantités reçues correspondent aux quantités
     * expédiées, sinon {@link DeliveryStatus#ECART_SIGNALE}. */
    DeliveryView confirm(String token, ConfirmDeliveryCommand command);

    record CreateDeliveryCommand(
            Long warehouseId, String destinationName, String destinationContact, String destinationPhone,
            /** Nombre de colis physiques — {@code null} ou {@code < 1} traité comme 1. */
            Integer packageCount, List<LineCommand> lines) {
    }

    record LineCommand(Long itemId, int quantityShipped) {
    }

    record ConfirmDeliveryCommand(
            String recipientName, String signatureReceptionnaire, List<ReceivedLineCommand> receivedLines,
            String discrepancyNote) {
    }

    record ReceivedLineCommand(Long lineId, int quantityReceived) {
    }

    record DeliveryView(
            Long id,
            /** Numéro affiché sur le bon et les étiquettes, format {@code <code tenant>-<année>-<id>}
             * (ex. "SNIESM-2026-7") — le code vient de {@code Tenant#code()}, pas figé sur SNIESM :
             * chaque service garde sa propre numérotation. */
            String numero,
            Long warehouseId,
            String warehouseName,
            String destinationName,
            String destinationContact,
            String destinationPhone,
            DeliveryStatus status,
            String confirmationToken,
            /** URL publique complète (scannable par le QR) — construite depuis
             * {@code sigep.public-frontend-base-url}. */
            String publicUrl,
            String signatureReceptionnaire,
            String recipientName,
            String discrepancyNote,
            int packageCount,
            /** Habillage du PDF (voir {@code TenantSettingsUseCases}) — {@code null} tant que le
             * tenant n'a pas configuré son organisation, auquel cas le générateur retombe sur un nom
             * par défaut. */
            String ministryName,
            String serviceName,
            List<LineView> lines,
            Instant createdAt,
            Instant confirmedAt
    ) {
    }

    record LineView(
            Long id,
            Long itemId,
            String itemName,
            String itemUnit,
            int quantityShipped,
            Integer quantityReceived
    ) {
    }
}
