package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.Document;

import java.time.LocalDate;
import java.util.List;

public interface DocumentUseCases {

    Document create(CreateDocumentCommand command);

    Document update(Long id, CreateDocumentCommand command);

    List<Document> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<Document> listPublic();

    void delete(Long id);

    record CreateDocumentCommand(String title, String category, Long fileAssetId, LocalDate publishedAt) {
    }
}
