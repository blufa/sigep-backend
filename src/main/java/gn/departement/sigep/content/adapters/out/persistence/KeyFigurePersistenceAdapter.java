package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.KeyFigureRepository;
import gn.departement.sigep.content.domain.KeyFigure;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class KeyFigurePersistenceAdapter implements KeyFigureRepository {

    private final KeyFigureJpaRepository jpaRepository;
    private final KeyFigureMapper mapper;

    KeyFigurePersistenceAdapter(KeyFigureJpaRepository jpaRepository, KeyFigureMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public KeyFigure save(KeyFigure keyFigure) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(keyFigure)));
    }

    @Override
    public Optional<KeyFigure> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<KeyFigure> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
