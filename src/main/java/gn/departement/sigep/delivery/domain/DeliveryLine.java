package gn.departement.sigep.delivery.domain;

/** @param quantityReceived {@code null} tant que la livraison n'est pas confirmée. */
public record DeliveryLine(
        Long id,
        Long deliveryId,
        Long itemId,
        int quantityShipped,
        Integer quantityReceived
) {
    public boolean hasDiscrepancy() {
        return quantityReceived != null && quantityReceived != quantityShipped;
    }
}
