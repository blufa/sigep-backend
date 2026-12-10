package gn.departement.sigep.businesscards.adapters.out.persistence;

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
@Table(name = "business_card_settings")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class BusinessCardSettingsJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "employee_id", nullable = false, unique = true)
    private Long employeeId;

    @Column(name = "show_qr_code", nullable = false)
    private Boolean showQrCode = true;

    @Column(name = "show_watermark", nullable = false)
    private Boolean showWatermark = true;

    @Column(name = "custom_logo_asset_id")
    private Long customLogoAssetId;
}
