package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.Document;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository {

    Document save(Document document);

    Optional<Document> findById(Long id);

    List<Document> findAllOrderByPublishedAtDesc();

    void deleteById(Long id);
}
