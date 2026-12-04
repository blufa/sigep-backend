package gn.departement.sigep.stock.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

@Entity
@Table(name = "stock_items")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class StockItemJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 100)
    private String category;

    private String unit;

    @Column(name = "package_label")
    private String packageLabel;

    @Column(name = "package_quantity")
    private Integer packageQuantity;

    @Column(nullable = false)
    private Boolean active = true;
}
