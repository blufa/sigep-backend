package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.KeyFigure;

import java.util.List;
import java.util.Optional;

public interface KeyFigureRepository {

    KeyFigure save(KeyFigure keyFigure);

    Optional<KeyFigure> findById(Long id);

    List<KeyFigure> findAllOrderBySortOrder();

    void deleteById(Long id);
}
