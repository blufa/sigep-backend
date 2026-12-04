package gn.departement.sigep.stock.application.port.out;

import gn.departement.sigep.stock.domain.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface WarehouseRepository {

    Warehouse save(Warehouse warehouse);

    Optional<Warehouse> findById(Long id);

    Page<Warehouse> findAll(Pageable pageable);

    void deleteById(Long id);
}
