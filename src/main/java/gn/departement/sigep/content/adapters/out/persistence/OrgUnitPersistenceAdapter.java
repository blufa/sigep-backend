package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.OrgUnitRepository;
import gn.departement.sigep.content.domain.OrgUnit;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class OrgUnitPersistenceAdapter implements OrgUnitRepository {

    private final OrgUnitJpaRepository jpaRepository;
    private final OrgUnitMapper mapper;

    OrgUnitPersistenceAdapter(OrgUnitJpaRepository jpaRepository, OrgUnitMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public OrgUnit save(OrgUnit orgUnit) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(orgUnit)));
    }

    @Override
    public Optional<OrgUnit> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<OrgUnit> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
