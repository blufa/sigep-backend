package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.ArticleUseCases;
import gn.departement.sigep.content.application.port.out.ArticleRepository;
import gn.departement.sigep.content.domain.Article;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService implements ArticleUseCases {

    private final ArticleRepository repository;
    private final PublicTenantAccess publicTenantAccess;

    public ArticleService(ArticleRepository repository, PublicTenantAccess publicTenantAccess) {
        this.repository = repository;
        this.publicTenantAccess = publicTenantAccess;
    }

    @Override
    public Article create(CreateArticleCommand command) {
        Article article = new Article(
                null, TenantContext.get(), command.title(), command.slug(), command.category(), command.excerpt(),
                command.body(), command.coverAssetId(), command.publishedAt(), command.published());
        return repository.save(article);
    }

    @Override
    public Article update(Long id, CreateArticleCommand command) {
        Article existing = get(id);
        Article updated = new Article(
                existing.id(), existing.tenantId(), command.title(), command.slug(), command.category(),
                command.excerpt(), command.body(), command.coverAssetId(), command.publishedAt(), command.published());
        return repository.save(updated);
    }

    @Override
    public List<Article> list() {
        return repository.findAllOrderByIdDesc();
    }

    @Override
    public List<Article> listPublic() {
        return publicTenantAccess.call(repository::findPublishedOrderByPublishedAtDesc);
    }

    @Override
    public Article getPublicBySlug(String slug) {
        return publicTenantAccess.call(() -> repository.findBySlug(slug)
                .filter(Article::published)
                .orElseThrow(() -> NotFoundException.of("Article", slug)));
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    private Article get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Article", id));
    }
}
