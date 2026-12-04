package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.application.port.out.WarehouseRepository;
import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class WarehousePersistenceAdapter implements WarehouseRepository {

    private final WarehouseJpaRepository jpaRepository;
    private final WarehouseMapper mapper;

    WarehousePersistenceAdapter(WarehouseJpaRepository jpaRepository, WarehouseMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Warehouse save(Warehouse warehouse) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(warehouse)));
    }

    @Override
    public Optional<Warehouse> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Warehouse> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
