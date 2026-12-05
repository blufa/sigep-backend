package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.DocumentUseCases;
import gn.departement.sigep.content.application.port.out.DocumentRepository;
import gn.departement.sigep.content.domain.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentService implements DocumentUseCases {

    private final DocumentRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public DocumentService(DocumentRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public Document create(CreateDocumentCommand command) {
        Document document = new Document(
                null, TenantContext.get(), command.title(), command.category(), command.fileAssetId(),
                command.publishedAt());
        return repository.save(document);
    }

    @Override
    public Document update(Long id, CreateDocumentCommand command) {
        Document existing = get(id);
        Document updated = new Document(
                existing.id(), existing.tenantId(), command.title(), command.category(), command.fileAssetId(),
                command.publishedAt());
        return repository.save(updated);
    }

    @Override
    public List<Document> list() {
        return repository.findAllOrderByPublishedAtDesc();
    }

    @Override
    public List<Document> listPublic() {
        return publicTenantAccess.call(repository::findAllOrderByPublishedAtDesc);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private Document get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Document", id));
    }
}
