package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.ArticleRepository;
import gn.departement.sigep.content.domain.Article;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class ArticlePersistenceAdapter implements ArticleRepository {

    private final ArticleJpaRepository jpaRepository;
    private final ArticleMapper mapper;

    ArticlePersistenceAdapter(ArticleJpaRepository jpaRepository, ArticleMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Article save(Article article) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(article)));
    }

    @Override
    public Optional<Article> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Article> findBySlug(String slug) {
        return jpaRepository.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public List<Article> findAllOrderByIdDesc() {
        return jpaRepository.findAllByOrderByIdDesc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Article> findPublishedOrderByPublishedAtDesc() {
        return jpaRepository.findAllByPublishedTrueOrderByPublishedAtDesc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
