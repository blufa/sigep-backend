package gn.departement.sigep.businesscards.adapters.out.persistence;

import gn.departement.sigep.businesscards.application.port.out.BusinessCardSettingsRepository;
import gn.departement.sigep.businesscards.domain.BusinessCardSettings;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class BusinessCardSettingsPersistenceAdapter implements BusinessCardSettingsRepository {

    private final BusinessCardSettingsJpaRepository jpaRepository;
    private final BusinessCardSettingsMapper mapper;

    BusinessCardSettingsPersistenceAdapter(BusinessCardSettingsJpaRepository jpaRepository, BusinessCardSettingsMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public BusinessCardSettings save(BusinessCardSettings settings) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(settings)));
    }

    @Override
    public Optional<BusinessCardSettings> findByEmployeeId(Long employeeId) {
        return jpaRepository.findByEmployeeId(employeeId).map(mapper::toDomain);
    }
}
