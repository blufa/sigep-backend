package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.Article;

import java.time.LocalDate;
import java.util.List;

public interface ArticleUseCases {

    Article create(CreateArticleCommand command);

    Article update(Long id, CreateArticleCommand command);

    List<Article> list();

    /** Accès public (sans authentification) — uniquement les articles publiés. */
    List<Article> listPublic();

    /** Accès public (sans authentification) — détail d'un article publié par son slug. */
    Article getPublicBySlug(String slug);

    void delete(Long id);

    record CreateArticleCommand(
            String title, String slug, String category, String excerpt, String body, Long coverAssetId,
            LocalDate publishedAt, boolean published) {
    }
}
