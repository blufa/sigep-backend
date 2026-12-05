package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.Article;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository {

    Article save(Article article);

    Optional<Article> findById(Long id);

    Optional<Article> findBySlug(String slug);

    List<Article> findAllOrderByIdDesc();

    List<Article> findPublishedOrderByPublishedAtDesc();

    void deleteById(Long id);
}
