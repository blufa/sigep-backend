package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.ContentAssetUseCases;
import gn.departement.sigep.content.application.port.out.ContentAssetRepository;
import gn.departement.sigep.content.domain.ContentAsset;
import org.springframework.stereotype.Service;

@Service
public class ContentAssetService implements ContentAssetUseCases {

    private final ContentAssetRepository repository;

    public ContentAssetService(ContentAssetRepository repository) {
        this.repository = repository;
    }

    @Override
    public ContentAsset upload(byte[] content, String contentType, String filename) {
        return repository.save(new ContentAsset(null, TenantContext.get(), content, contentType, filename));
    }

    @Override
    public ContentAsset get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Fichier", id));
    }
}
