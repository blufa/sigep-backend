package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.DocumentRequest;
import gn.departement.sigep.content.adapters.in.web.dto.DocumentResponse;
import gn.departement.sigep.content.application.port.in.DocumentUseCases;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DocumentController {

    private final DocumentUseCases useCases;

    public DocumentController(DocumentUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/documents")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DocumentResponse> list() {
        return useCases.list().stream().map(DocumentResponse::from).toList();
    }

    @GetMapping("/api/public/content/documents")
    public List<DocumentResponse> listPublic() {
        return useCases.listPublic().stream().map(DocumentResponse::from).toList();
    }

    @PostMapping("/api/content/documents")
    @PreAuthorize("hasRole('ADMIN')")
    public DocumentResponse create(@Valid @RequestBody DocumentRequest request) {
        return DocumentResponse.from(useCases.create(new DocumentUseCases.CreateDocumentCommand(
                request.title(), request.category(), request.fileAssetId(), request.publishedAt())));
    }

    @PutMapping("/api/content/documents/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DocumentResponse update(@PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return DocumentResponse.from(useCases.update(id, new DocumentUseCases.CreateDocumentCommand(
                request.title(), request.category(), request.fileAssetId(), request.publishedAt())));
    }

    @DeleteMapping("/api/content/documents/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
