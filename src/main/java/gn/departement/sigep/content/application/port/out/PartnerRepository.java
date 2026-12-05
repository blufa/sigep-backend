package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.Partner;

import java.util.List;
import java.util.Optional;

public interface PartnerRepository {

    Partner save(Partner partner);

    Optional<Partner> findById(Long id);

    List<Partner> findAllOrderBySortOrder();

    void deleteById(Long id);
}
