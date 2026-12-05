package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.DocumentRepository;
import gn.departement.sigep.content.domain.Document;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class DocumentPersistenceAdapter implements DocumentRepository {

    private final DocumentJpaRepository jpaRepository;
    private final DocumentMapper mapper;

    DocumentPersistenceAdapter(DocumentJpaRepository jpaRepository, DocumentMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Document save(Document document) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(document)));
    }

    @Override
    public Optional<Document> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Document> findAllOrderByPublishedAtDesc() {
        return jpaRepository.findAllByOrderByPublishedAtDesc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
