package gn.departement.sigep.delivery.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Pas de filtre tenant : une ligne n'est jamais lue directement, toujours via
 * {@code DeliveryPersistenceAdapter} qui résout d'abord le bon parent (lui filtré). */
@Entity
@Table(name = "delivery_lines")
@Getter
@Setter
@NoArgsConstructor
class DeliveryLineJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "delivery_id", nullable = false)
    private Long deliveryId;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "quantity_shipped", nullable = false)
    private Integer quantityShipped;

    @Column(name = "quantity_received")
    private Integer quantityReceived;
}
