package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.Article;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface ArticleMapper {

    Article toDomain(ArticleJpaEntity entity);

    ArticleJpaEntity toEntity(Article domain);
}
