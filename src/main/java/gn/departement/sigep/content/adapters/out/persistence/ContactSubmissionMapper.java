package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.ContactSubmission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface ContactSubmissionMapper {

    ContactSubmission toDomain(ContactSubmissionJpaEntity entity);

    ContactSubmissionJpaEntity toEntity(ContactSubmission domain);
}
