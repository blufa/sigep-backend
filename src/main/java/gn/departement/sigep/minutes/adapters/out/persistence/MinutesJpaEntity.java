package gn.departement.sigep.minutes.adapters.out.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "meeting_minutes")
@Filter(name = "tenantFilter")
@Getter
@Setter
@NoArgsConstructor
class MinutesJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(nullable = false)
    private String numero;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime debut;

    private LocalTime fin;

    @Column(nullable = false)
    private String objet;

    private String lieu;
    private String president;
    private String secretaire;

    @Column(columnDefinition = "TEXT")
    private String divers;

    @Column(name = "signature_secretaire", columnDefinition = "TEXT")
    private String signatureSecretaire;

    @Column(name = "signature_president", columnDefinition = "TEXT")
    private String signaturePresident;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "meeting_minutes_presents", joinColumns = @JoinColumn(name = "minutes_id"))
    @OrderColumn(name = "list_index")
    @Column(name = "name", nullable = false)
    private List<String> presents = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "meeting_minutes_absents", joinColumns = @JoinColumn(name = "minutes_id"))
    @OrderColumn(name = "list_index")
    @Column(name = "name", nullable = false)
    private List<String> absents = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "meeting_minutes_points", joinColumns = @JoinColumn(name = "minutes_id"))
    @OrderColumn(name = "list_index")
    private List<MinutesPointEmbeddable> points = new ArrayList<>();
}
