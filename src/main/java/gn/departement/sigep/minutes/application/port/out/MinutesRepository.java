package gn.departement.sigep.minutes.application.port.out;

import gn.departement.sigep.minutes.domain.MeetingMinutes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface MinutesRepository {

    MeetingMinutes save(MeetingMinutes minutes);

    Optional<MeetingMinutes> findById(Long id);

    Page<MeetingMinutes> findAll(Pageable pageable);

    void deleteById(Long id);

    /** Nombre de PV déjà créés cette année (tenant courant, filtre Hibernate) — base du numéro
     * généré à la création, voir {@code MinutesService#nextNumero}. */
    long countCreatedInYear(int year);
}
