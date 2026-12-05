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
@Table(name = "team_members")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class TeamMemberJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(nullable = false)
    private String name;

    private String role;

    @Column(name = "photo_asset_id")
    private Long photoAssetId;

    @Column(columnDefinition = "TEXT")
    private String quote;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
