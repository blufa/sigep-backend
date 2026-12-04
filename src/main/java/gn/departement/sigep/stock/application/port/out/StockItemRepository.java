package gn.departement.sigep.stock.application.port.out;

import gn.departement.sigep.stock.domain.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface StockItemRepository {

    StockItem save(StockItem item);

    Optional<StockItem> findById(Long id);

    Page<StockItem> findAll(Pageable pageable);

    void deleteById(Long id);
}
