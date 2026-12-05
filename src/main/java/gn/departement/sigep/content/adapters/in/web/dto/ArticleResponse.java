package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.Article;

import java.time.LocalDate;

public record ArticleResponse(
        Long id, String title, String slug, String category, String excerpt, String body, Long coverAssetId,
        LocalDate publishedAt, boolean published) {

    public static ArticleResponse from(Article article) {
        return new ArticleResponse(
                article.id(), article.title(), article.slug(), article.category(), article.excerpt(),
                article.body(), article.coverAssetId(), article.publishedAt(), article.published());
    }
}
