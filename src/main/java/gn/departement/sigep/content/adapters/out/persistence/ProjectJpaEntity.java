package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.ProjectStatus;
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

@Entity
@Table(name = "projects")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class ProjectJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(nullable = false)
    private String title;

    private String category;

    private String region;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "before_photo_asset_id")
    private Long beforePhotoAssetId;

    @Column(name = "after_photo_asset_id")
    private Long afterPhotoAssetId;

    private String funding;

    private String contractor;

    private String beneficiaries;

    private String location;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
