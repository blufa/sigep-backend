package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.PartnerRepository;
import gn.departement.sigep.content.domain.Partner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class PartnerPersistenceAdapter implements PartnerRepository {

    private final PartnerJpaRepository jpaRepository;
    private final PartnerMapper mapper;

    PartnerPersistenceAdapter(PartnerJpaRepository jpaRepository, PartnerMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Partner save(Partner partner) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(partner)));
    }

    @Override
    public Optional<Partner> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Partner> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
