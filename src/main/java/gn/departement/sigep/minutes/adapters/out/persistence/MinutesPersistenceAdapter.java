package gn.departement.sigep.minutes.adapters.out.persistence;

import gn.departement.sigep.minutes.application.port.out.MinutesRepository;
import gn.departement.sigep.minutes.domain.MeetingMinutes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

@Component
class MinutesPersistenceAdapter implements MinutesRepository {

    private final MinutesJpaRepository jpaRepository;
    private final MinutesMapper mapper;

    MinutesPersistenceAdapter(MinutesJpaRepository jpaRepository, MinutesMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public MeetingMinutes save(MeetingMinutes minutes) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(minutes)));
    }

    @Override
    public Optional<MeetingMinutes> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<MeetingMinutes> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public long countCreatedInYear(int year) {
        ZoneId zone = ZoneId.of("Africa/Conakry");
        var start = ZonedDateTime.of(year, 1, 1, 0, 0, 0, 0, zone).toInstant();
        var end = ZonedDateTime.of(year + 1, 1, 1, 0, 0, 0, 0, zone).toInstant();
        return jpaRepository.countByCreatedAtBetween(start, end);
    }
}
