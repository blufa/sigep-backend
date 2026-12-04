package gn.departement.sigep.delivery.adapters.out.persistence;

import gn.departement.sigep.delivery.domain.DeliveryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.time.Instant;

/** Ne porte pas les lignes — assemblées séparément par {@code DeliveryPersistenceAdapter} depuis
 * {@link DeliveryLineJpaEntity} (même choix de simplicité que les autres modules : pas de graphe
 * JPA {@code @OneToMany}, l'agrégat est recomposé dans l'adaptateur). */
@Entity
@Table(name = "deliveries")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class DeliveryJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "destination_name", nullable = false)
    private String destinationName;

    private String destinationContact;

    @Column(name = "destination_phone")
    private String destinationPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeliveryStatus status;

    @Column(name = "confirmation_token", nullable = false, unique = true)
    private String confirmationToken;

    @Column(name = "signature_receptionnaire", columnDefinition = "TEXT")
    private String signatureReceptionnaire;

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "discrepancy_note", columnDefinition = "TEXT")
    private String discrepancyNote;

    @Column(name = "package_count", nullable = false)
    private Integer packageCount = 1;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;
}
