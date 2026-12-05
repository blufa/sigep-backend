package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.Document;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface DocumentMapper {

    Document toDomain(DocumentJpaEntity entity);

    DocumentJpaEntity toEntity(Document domain);
}
