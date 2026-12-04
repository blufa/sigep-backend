package gn.departement.sigep.recipients.adapters.out.persistence;

import gn.departement.sigep.recipients.application.port.out.DeliveryRecipientRepository;
import gn.departement.sigep.recipients.domain.DeliveryRecipient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class DeliveryRecipientPersistenceAdapter implements DeliveryRecipientRepository {

    private final DeliveryRecipientJpaRepository jpaRepository;
    private final DeliveryRecipientMapper mapper;

    DeliveryRecipientPersistenceAdapter(DeliveryRecipientJpaRepository jpaRepository, DeliveryRecipientMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public DeliveryRecipient save(DeliveryRecipient recipient) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(recipient)));
    }

    @Override
    public Optional<DeliveryRecipient> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<DeliveryRecipient> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
