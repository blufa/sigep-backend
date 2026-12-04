package gn.departement.sigep.delivery.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.BusinessRuleException;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.communication.application.port.in.SmsUseCases;
import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases;
import gn.departement.sigep.delivery.application.port.out.DeliveryPdfRenderer;
import gn.departement.sigep.delivery.application.port.out.DeliveryRepository;
import gn.departement.sigep.delivery.domain.Delivery;
import gn.departement.sigep.delivery.domain.DeliveryLine;
import gn.departement.sigep.delivery.domain.DeliveryStatus;
import gn.departement.sigep.platform.application.port.in.TenantSettingsUseCases;
import gn.departement.sigep.platform.domain.Tenant;
import gn.departement.sigep.stock.application.port.in.StockItemUseCases;
import gn.departement.sigep.stock.application.port.in.StockMovementUseCases;
import gn.departement.sigep.stock.application.port.in.WarehouseUseCases;
import gn.departement.sigep.stock.domain.MovementDirection;
import gn.departement.sigep.stock.domain.StockItem;
import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class DeliveryService implements DeliveryUseCases {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final DeliveryRepository repository;
    private final StockItemUseCases stockItemUseCases;
    private final WarehouseUseCases warehouseUseCases;
    private final StockMovementUseCases stockMovementUseCases;
    private final DeliveryPdfRenderer pdfRenderer;
    private final TenantSettingsUseCases tenantSettingsUseCases;
    private final SmsUseCases smsUseCases;
    private final String publicFrontendBaseUrl;

    public DeliveryService(
            DeliveryRepository repository,
            StockItemUseCases stockItemUseCases,
            WarehouseUseCases warehouseUseCases,
            StockMovementUseCases stockMovementUseCases,
            DeliveryPdfRenderer pdfRenderer,
            TenantSettingsUseCases tenantSettingsUseCases,
            SmsUseCases smsUseCases,
            @Value("${sigep.public-frontend-base-url}") String publicFrontendBaseUrl) {
        this.repository = repository;
        this.stockItemUseCases = stockItemUseCases;
        this.warehouseUseCases = warehouseUseCases;
        this.stockMovementUseCases = stockMovementUseCases;
        this.pdfRenderer = pdfRenderer;
        this.tenantSettingsUseCases = tenantSettingsUseCases;
        this.smsUseCases = smsUseCases;
        this.publicFrontendBaseUrl = publicFrontendBaseUrl;
    }

    @Override
    public DeliveryView create(CreateDeliveryCommand command) {
        if (command.lines() == null || command.lines().isEmpty()) {
            throw new BusinessRuleException(
                    "DELIVERY_EMPTY", "Le bon de livraison doit contenir au moins une ligne", HttpStatus.BAD_REQUEST);
        }
        Warehouse warehouse = warehouseUseCases.get(command.warehouseId());
        List<DeliveryLine> lines = command.lines().stream()
                .map(line -> {
                    stockItemUseCases.get(line.itemId());
                    return new DeliveryLine(null, null, line.itemId(), line.quantityShipped(), null);
                })
                .toList();

        int packageCount = command.packageCount() != null && command.packageCount() > 0 ? command.packageCount() : 1;
        Delivery delivery = new Delivery(
                null, TenantContext.get(), command.warehouseId(), command.destinationName(), command.destinationContact(),
                command.destinationPhone(), DeliveryStatus.EN_TRANSIT, generateToken(), null, null, null, packageCount,
                lines, Instant.now(), null);
        Delivery saved = repository.save(delivery);

        LocalDate today = LocalDate.now();
        for (DeliveryLine line : saved.lines()) {
            stockMovementUseCases.create(new StockMovementUseCases.CreateMovementCommand(
                    saved.warehouseId(), line.itemId(), MovementDirection.SORTIE, line.quantityShipped(), today,
                    "Livraison #" + saved.id(), null));
        }

        DeliveryView view = toView(saved, warehouse, itemsById(saved.lines()));
        notifyRecipient(saved, view);
        return view;
    }

    /** SMS envoyé au destinataire avec le lien de confirmation, en plus du QR imprimé sur le bon —
     * utile si le document papier s'égare, ou pour confirmer avant même l'arrivée du livreur.
     * {@code SmsUseCases#sendSms} ne lève jamais d'exception et n'envoie rien si le téléphone est
     * vide : ne met donc jamais en péril la création du bon, déjà persistée à ce stade. */
    private void notifyRecipient(Delivery delivery, DeliveryView view) {
        String serviceName = view.serviceName() != null && !view.serviceName().isBlank() ? view.serviceName() : "SIGEP";
        String message = serviceName + " : bon de livraison N° " + delivery.id() + " pour " + delivery.destinationName()
                + ". Confirmez la réception ici : " + view.publicUrl();
        smsUseCases.sendSms(delivery.destinationPhone(), message);
    }

    @Override
    public DeliveryView get(Long id) {
        return toView(getOrThrow(id));
    }

    @Override
    public PageResponse<DeliveryView> list(DeliveryStatus status, Pageable pageable) {
        Page<Delivery> page = repository.findAll(status, pageable);
        List<DeliveryView> views = page.getContent().stream().map(this::toView).toList();
        return PageResponse.from(page, views);
    }

    @Override
    public byte[] generatePdf(Long id) {
        return pdfRenderer.render(toView(getOrThrow(id)), currentLogo());
    }

    private DeliveryPdfRenderer.OrganizationLogo currentLogo() {
        var logo = tenantSettingsUseCases.getLogo(TenantContext.get());
        return logo != null
                ? new DeliveryPdfRenderer.OrganizationLogo(logo.content(), logo.contentType())
                : DeliveryPdfRenderer.OrganizationLogo.NONE;
    }

    @Override
    public DeliveryView getByToken(String token) {
        Delivery delivery = repository.findByConfirmationToken(token)
                .orElseThrow(() -> new NotFoundException("Bon de livraison introuvable"));
        TenantContext.set(delivery.tenantId());
        try {
            return toView(delivery);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public DeliveryView confirm(String token, ConfirmDeliveryCommand command) {
        Delivery delivery = repository.findByConfirmationToken(token)
                .orElseThrow(() -> new NotFoundException("Bon de livraison introuvable"));
        if (delivery.status() != DeliveryStatus.EN_TRANSIT) {
            throw new BusinessRuleException(
                    "DELIVERY_ALREADY_CONFIRMED", "Ce bon de livraison a déjà été confirmé", HttpStatus.CONFLICT);
        }
        TenantContext.set(delivery.tenantId());
        try {
            Map<Long, Integer> receivedByLineId = command.receivedLines().stream()
                    .collect(java.util.stream.Collectors.toMap(ReceivedLineCommand::lineId, ReceivedLineCommand::quantityReceived));

            List<DeliveryLine> updatedLines = delivery.lines().stream()
                    .map(line -> {
                        Integer received = receivedByLineId.get(line.id());
                        if (received == null) {
                            throw new BusinessRuleException(
                                    "DELIVERY_LINE_MISSING", "Quantité reçue manquante pour une ligne du bon",
                                    HttpStatus.BAD_REQUEST);
                        }
                        return new DeliveryLine(line.id(), line.deliveryId(), line.itemId(), line.quantityShipped(), received);
                    })
                    .toList();

            boolean hasDiscrepancy = updatedLines.stream().anyMatch(DeliveryLine::hasDiscrepancy);
            Delivery updated = new Delivery(
                    delivery.id(), delivery.tenantId(), delivery.warehouseId(), delivery.destinationName(),
                    delivery.destinationContact(), delivery.destinationPhone(),
                    hasDiscrepancy ? DeliveryStatus.ECART_SIGNALE : DeliveryStatus.CONFIRMEE, delivery.confirmationToken(),
                    command.signatureReceptionnaire(), command.recipientName(), command.discrepancyNote(),
                    delivery.packageCount(), updatedLines, delivery.createdAt(), Instant.now());
            return toView(repository.save(updated));
        } finally {
            TenantContext.clear();
        }
    }

    private Delivery getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Bon de livraison", id));
    }

    private Map<Long, StockItem> itemsById(List<DeliveryLine> lines) {
        return lines.stream().collect(java.util.stream.Collectors.toMap(
                DeliveryLine::itemId, line -> stockItemUseCases.get(line.itemId()), (a, b) -> a));
    }

    private DeliveryView toView(Delivery delivery) {
        Warehouse warehouse = warehouseUseCases.get(delivery.warehouseId());
        return toView(delivery, warehouse, itemsById(delivery.lines()));
    }

    private DeliveryView toView(Delivery delivery, Warehouse warehouse, Map<Long, StockItem> itemsById) {
        List<LineView> lineViews = delivery.lines().stream()
                .map(line -> {
                    StockItem item = itemsById.get(line.itemId());
                    return new LineView(
                            line.id(), line.itemId(), item != null ? item.name() : "Article supprimé",
                            item != null ? item.unit() : null, line.quantityShipped(), line.quantityReceived());
                })
                .toList();
        Tenant organization = tenantSettingsUseCases.getCurrent();
        return new DeliveryView(
                delivery.id(), numero(organization, delivery), delivery.warehouseId(),
                warehouse != null ? warehouse.name() : "Entrepôt supprimé",
                delivery.destinationName(), delivery.destinationContact(), delivery.destinationPhone(), delivery.status(),
                delivery.confirmationToken(), publicFrontendBaseUrl + "/deliveries/confirm/" + delivery.confirmationToken(),
                delivery.signatureReceptionnaire(), delivery.recipientName(), delivery.discrepancyNote(),
                delivery.packageCount(), organization.ministryName(), organization.serviceName(),
                lineViews, delivery.createdAt(), delivery.confirmedAt());
    }

    /** {@code <code tenant>-<année>-<id sur 4 chiffres>} (ex. "SNIESM-2026-0001") — le code vient de
     * {@code Tenant#code()}, jamais figé sur "SNIESM" : chaque service garde sa propre numérotation. */
    private String numero(Tenant organization, Delivery delivery) {
        int year = java.time.ZonedDateTime.ofInstant(delivery.createdAt(), ZoneId.of("Africa/Conakry")).getYear();
        return organization.code() + "-" + year + "-" + String.format("%04d", delivery.id());
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
