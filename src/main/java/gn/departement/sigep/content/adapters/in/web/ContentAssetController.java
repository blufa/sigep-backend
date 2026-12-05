package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.application.port.in.ContentAssetUseCases;
import gn.departement.sigep.content.domain.ContentAsset;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
public class ContentAssetController {

    private final ContentAssetUseCases useCases;

    public ContentAssetController(ContentAssetUseCases useCases) {
        this.useCases = useCases;
    }

    /** @return {@code {"id": 42}} — à référencer depuis le champ *AssetId du contenu concerné
     * (ex. {@code ArticleRequest.coverImageAssetId}). */
    @PostMapping("/api/content/assets")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Long> upload(@RequestParam("file") MultipartFile file) {
        try {
            ContentAsset asset = useCases.upload(file.getBytes(), file.getContentType(), file.getOriginalFilename());
            return Map.of("id", asset.id());
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier envoyé", e);
        }
    }

    /** Public (sans authentification) — le site vitrine affiche directement l'image/le PDF via
     * cette URL, sans jamais se connecter. */
    @GetMapping("/api/public/content/assets/{id}")
    public ResponseEntity<byte[]> get(@PathVariable Long id) {
        ContentAsset asset = useCases.get(id);
        MediaType mediaType = asset.contentType() != null
                ? MediaType.parseMediaType(asset.contentType())
                : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok().contentType(mediaType).body(asset.content());
    }
}
