package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.ArticleRequest;
import gn.departement.sigep.content.adapters.in.web.dto.ArticleResponse;
import gn.departement.sigep.content.application.port.in.ArticleUseCases;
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
public class ArticleController {

    private final ArticleUseCases useCases;

    public ArticleController(ArticleUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/articles")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ArticleResponse> list() {
        return useCases.list().stream().map(ArticleResponse::from).toList();
    }

    @GetMapping("/api/public/content/articles")
    public List<ArticleResponse> listPublic() {
        return useCases.listPublic().stream().map(ArticleResponse::from).toList();
    }

    @GetMapping("/api/public/content/articles/{slug}")
    public ArticleResponse getPublicBySlug(@PathVariable String slug) {
        return ArticleResponse.from(useCases.getPublicBySlug(slug));
    }

    @PostMapping("/api/content/articles")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return ArticleResponse.from(useCases.create(new ArticleUseCases.CreateArticleCommand(
                request.title(), request.slug(), request.category(), request.excerpt(), request.body(),
                request.coverAssetId(), request.publishedAt(), request.published())));
    }

    @PutMapping("/api/content/articles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return ArticleResponse.from(useCases.update(id, new ArticleUseCases.CreateArticleCommand(
                request.title(), request.slug(), request.category(), request.excerpt(), request.body(),
                request.coverAssetId(), request.publishedAt(), request.published())));
    }

    @DeleteMapping("/api/content/articles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
