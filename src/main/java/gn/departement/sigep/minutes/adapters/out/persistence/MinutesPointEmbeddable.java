package gn.departement.sigep.minutes.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
class MinutesPointEmbeddable {

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String discussion;

    @Column(columnDefinition = "TEXT")
    private String decision;
}
