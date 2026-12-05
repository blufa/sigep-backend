package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.Attribution;

import java.util.List;
import java.util.Optional;

public interface AttributionRepository {

    Attribution save(Attribution attribution);

    Optional<Attribution> findById(Long id);

    List<Attribution> findAllOrderBySortOrder();

    void deleteById(Long id);
}
