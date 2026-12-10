package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.domain.PageKey;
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
@Table(name = "site_pages")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class SitePageJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "page_key", nullable = false, length = 50)
    private PageKey pageKey;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String body;

    @Column(name = "image_asset_id")
    private Long imageAssetId;
}
