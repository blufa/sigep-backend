package gn.departement.sigep.content.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface ArticleJpaRepository extends JpaRepository<ArticleJpaEntity, Long> {

    Optional<ArticleJpaEntity> findBySlug(String slug);

    List<ArticleJpaEntity> findAllByOrderByIdDesc();

    List<ArticleJpaEntity> findAllByPublishedTrueOrderByPublishedAtDesc();
}
