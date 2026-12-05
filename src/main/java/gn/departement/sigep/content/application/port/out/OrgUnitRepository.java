package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.OrgUnit;

import java.util.List;
import java.util.Optional;

public interface OrgUnitRepository {

    OrgUnit save(OrgUnit orgUnit);

    Optional<OrgUnit> findById(Long id);

    List<OrgUnit> findAllOrderBySortOrder();

    void deleteById(Long id);
}
