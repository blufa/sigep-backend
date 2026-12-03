package gn.departement.sigep.delivery.adapters.in.web;

import gn.departement.sigep.delivery.adapters.in.web.dto.ConfirmDeliveryRequest;
import gn.departement.sigep.delivery.adapters.in.web.dto.DeliveryResponse;
import gn.departement.sigep.delivery.adapters.in.web.dto.ReceivedLineRequest;
import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultation et confirmation de réception d'un bon de livraison, sans authentification — le
 * directeur de l'école destinataire n'a pas de compte SIGEP. Sécurisé uniquement par le jeton
 * imprévisible porté par le QR du bon (voir {@code DeliveryRepository#findByConfirmationToken}),
 * même principe que {@code PublicBadgeController}.
 */
@RestController
@RequestMapping("/api/public/deliveries")
public class PublicDeliveryController {

    private final DeliveryUseCases useCases;

    public PublicDeliveryController(DeliveryUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/{token}")
    public DeliveryResponse get(@PathVariable String token) {
        return DeliveryResponse.from(useCases.getByToken(token));
    }

    @PostMapping("/{token}/confirm")
    public DeliveryResponse confirm(@PathVariable String token, @Valid @RequestBody ConfirmDeliveryRequest request) {
        var receivedLines = request.receivedLines().stream()
                .map((ReceivedLineRequest l) -> new DeliveryUseCases.ReceivedLineCommand(l.lineId(), l.quantityReceived()))
                .toList();
        return DeliveryResponse.from(useCases.confirm(token, new DeliveryUseCases.ConfirmDeliveryCommand(
                request.recipientName(), request.signatureReceptionnaire(), receivedLines, request.discrepancyNote())));
    }
}
