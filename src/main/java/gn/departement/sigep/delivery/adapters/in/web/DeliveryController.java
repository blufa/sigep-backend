package gn.departement.sigep.delivery.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.delivery.adapters.in.web.dto.DeliveryRequest;
import gn.departement.sigep.delivery.adapters.in.web.dto.DeliveryResponse;
import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases;
import gn.departement.sigep.delivery.domain.DeliveryStatus;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deliveries")
@PreAuthorize("hasRole('ADMIN')")
public class DeliveryController {

    private final DeliveryUseCases useCases;

    public DeliveryController(DeliveryUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<DeliveryResponse> list(@RequestParam(required = false) DeliveryStatus status, Pageable pageable) {
        PageResponse<DeliveryUseCases.DeliveryView> page = useCases.list(status, pageable);
        return new PageResponse<>(
                page.items().stream().map(DeliveryResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @GetMapping("/{id}")
    public DeliveryResponse get(@PathVariable Long id) {
        return DeliveryResponse.from(useCases.get(id));
    }

    @PostMapping
    public DeliveryResponse create(@Valid @RequestBody DeliveryRequest request) {
        var lines = request.lines().stream()
                .map(l -> new DeliveryUseCases.LineCommand(l.itemId(), l.quantityShipped()))
                .toList();
        return DeliveryResponse.from(useCases.create(new DeliveryUseCases.CreateDeliveryCommand(
                request.warehouseId(), request.destinationName(), request.destinationContact(),
                request.destinationPhone(), request.packageCount(), lines)));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdf = useCases.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"bon-livraison-" + id + ".pdf\"")
                .body(pdf);
    }
}
