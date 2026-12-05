package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.MediaType;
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
@Table(name = "media_items")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class MediaItemJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(nullable = false)
    private String title;

    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaType type;

    @Column(name = "asset_id")
    private Long assetId;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
