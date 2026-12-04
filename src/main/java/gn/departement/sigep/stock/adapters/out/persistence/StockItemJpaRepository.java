package gn.departement.sigep.stock.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, Long> {
}
