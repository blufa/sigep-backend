package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.ContactSubmissionRepository;
import gn.departement.sigep.content.domain.ContactSubmission;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class ContactSubmissionPersistenceAdapter implements ContactSubmissionRepository {

    private final ContactSubmissionJpaRepository jpaRepository;
    private final ContactSubmissionMapper mapper;

    ContactSubmissionPersistenceAdapter(ContactSubmissionJpaRepository jpaRepository, ContactSubmissionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ContactSubmission save(ContactSubmission contactSubmission) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(contactSubmission)));
    }

    @Override
    public Optional<ContactSubmission> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<ContactSubmission> findAllOrderByReceivedAtDesc() {
        return jpaRepository.findAllByOrderByReceivedAtDesc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
