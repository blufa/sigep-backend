package gn.departement.sigep.stock.adapters.out.persistence;

import gn.departement.sigep.stock.application.port.out.StockItemRepository;
import gn.departement.sigep.stock.domain.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class StockItemPersistenceAdapter implements StockItemRepository {

    private final StockItemJpaRepository jpaRepository;
    private final StockItemMapper mapper;

    StockItemPersistenceAdapter(StockItemJpaRepository jpaRepository, StockItemMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public StockItem save(StockItem item) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(item)));
    }

    @Override
    public Optional<StockItem> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<StockItem> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
