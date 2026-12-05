package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.MediaItemRequest;
import gn.departement.sigep.content.adapters.in.web.dto.MediaItemResponse;
import gn.departement.sigep.content.application.port.in.MediaItemUseCases;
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
public class MediaItemController {

    private final MediaItemUseCases useCases;

    public MediaItemController(MediaItemUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/media-items")
    @PreAuthorize("hasRole('ADMIN')")
    public List<MediaItemResponse> list() {
        return useCases.list().stream().map(MediaItemResponse::from).toList();
    }

    @GetMapping("/api/public/content/media-items")
    public List<MediaItemResponse> listPublic() {
        return useCases.listPublic().stream().map(MediaItemResponse::from).toList();
    }

    @PostMapping("/api/content/media-items")
    @PreAuthorize("hasRole('ADMIN')")
    public MediaItemResponse create(@Valid @RequestBody MediaItemRequest request) {
        return MediaItemResponse.from(useCases.create(new MediaItemUseCases.CreateMediaItemCommand(
                request.title(), request.category(), request.type(), request.assetId(), request.videoUrl(),
                request.sortOrder())));
    }

    @PutMapping("/api/content/media-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MediaItemResponse update(@PathVariable Long id, @Valid @RequestBody MediaItemRequest request) {
        return MediaItemResponse.from(useCases.update(id, new MediaItemUseCases.CreateMediaItemCommand(
                request.title(), request.category(), request.type(), request.assetId(), request.videoUrl(),
                request.sortOrder())));
    }

    @DeleteMapping("/api/content/media-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
