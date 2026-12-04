package gn.departement.sigep.delivery.adapters.out.persistence;

import gn.departement.sigep.delivery.application.port.out.DeliveryRepository;
import gn.departement.sigep.delivery.domain.Delivery;
import gn.departement.sigep.delivery.domain.DeliveryLine;
import gn.departement.sigep.delivery.domain.DeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class DeliveryPersistenceAdapter implements DeliveryRepository {

    private final DeliveryJpaRepository jpaRepository;
    private final DeliveryLineJpaRepository lineJpaRepository;
    private final DeliveryMapper mapper;

    DeliveryPersistenceAdapter(
            DeliveryJpaRepository jpaRepository, DeliveryLineJpaRepository lineJpaRepository, DeliveryMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.lineJpaRepository = lineJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Delivery save(Delivery delivery) {
        DeliveryJpaEntity savedEntity = jpaRepository.save(mapper.toEntity(delivery));
        List<DeliveryLine> savedLines = delivery.lines().stream()
                .map(line -> {
                    DeliveryLineJpaEntity lineEntity = mapper.toEntity(line);
                    lineEntity.setDeliveryId(savedEntity.getId());
                    return mapper.toDomain(lineJpaRepository.save(lineEntity));
                })
                .toList();
        return withLines(mapper.toDomain(savedEntity), savedLines);
    }

    @Override
    public Optional<Delivery> findById(Long id) {
        return jpaRepository.findById(id).map(entity -> withLines(mapper.toDomain(entity), linesFor(entity.getId())));
    }

    @Override
    public Optional<Delivery> findByConfirmationToken(String token) {
        return jpaRepository.findByConfirmationToken(token)
                .map(entity -> withLines(mapper.toDomain(entity), linesFor(entity.getId())));
    }

    @Override
    public Page<Delivery> findAll(DeliveryStatus status, Pageable pageable) {
        Page<DeliveryJpaEntity> page = status != null ? jpaRepository.findByStatus(status, pageable) : jpaRepository.findAll(pageable);
        return page.map(entity -> withLines(mapper.toDomain(entity), linesFor(entity.getId())));
    }

    private List<DeliveryLine> linesFor(Long deliveryId) {
        return lineJpaRepository.findByDeliveryId(deliveryId).stream().map(mapper::toDomain).toList();
    }

    private Delivery withLines(Delivery delivery, List<DeliveryLine> lines) {
        return new Delivery(
                delivery.id(), delivery.tenantId(), delivery.warehouseId(), delivery.destinationName(),
                delivery.destinationContact(), delivery.destinationPhone(), delivery.status(), delivery.confirmationToken(),
                delivery.signatureReceptionnaire(), delivery.recipientName(), delivery.discrepancyNote(),
                delivery.packageCount(), lines, delivery.createdAt(), delivery.confirmedAt());
    }
}
