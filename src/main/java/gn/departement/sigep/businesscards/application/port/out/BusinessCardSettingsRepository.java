package gn.departement.sigep.businesscards.application.port.out;

import gn.departement.sigep.businesscards.domain.BusinessCardSettings;

import java.util.Optional;

public interface BusinessCardSettingsRepository {

    BusinessCardSettings save(BusinessCardSettings settings);

    Optional<BusinessCardSettings> findByEmployeeId(Long employeeId);
}
