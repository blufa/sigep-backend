package gn.departement.sigep.content.adapters.out.persistence;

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
@Table(name = "attributions")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class AttributionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Points-clés encodés en JSON (ex. {@code ["Point 1","Point 2"]}) — pas de table enfant pour
     * une simple liste de 2-3 courtes chaînes, voir {@code AttributionPersistenceAdapter} pour la
     * (dé)sérialisation. */
    @Column(name = "key_points", columnDefinition = "TEXT")
    private String keyPointsJson;
}
