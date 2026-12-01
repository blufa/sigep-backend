package gn.departement.sigep.minutes.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.meetings.application.port.out.MeetingRepository;
import gn.departement.sigep.meetings.domain.Meeting;
import gn.departement.sigep.minutes.application.port.in.MinutesUseCases;
import gn.departement.sigep.minutes.application.port.out.MinutesPdfRenderer;
import gn.departement.sigep.minutes.application.port.out.MinutesPdfView;
import gn.departement.sigep.minutes.application.port.out.MinutesRepository;
import gn.departement.sigep.minutes.domain.MeetingMinutes;
import gn.departement.sigep.platform.application.port.in.TenantSettingsUseCases;
import gn.departement.sigep.platform.domain.OrganizationLogo;
import gn.departement.sigep.platform.domain.Tenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
public class MinutesService implements MinutesUseCases {

    private static final ZoneId ZONE = ZoneId.of("Africa/Conakry");

    private final MinutesRepository repository;
    private final MeetingRepository meetingRepository;
    private final TenantSettingsUseCases tenantSettingsUseCases;
    private final MinutesPdfRenderer renderer;

    public MinutesService(
            MinutesRepository repository, MeetingRepository meetingRepository,
            TenantSettingsUseCases tenantSettingsUseCases, MinutesPdfRenderer renderer) {
        this.repository = repository;
        this.meetingRepository = meetingRepository;
        this.tenantSettingsUseCases = tenantSettingsUseCases;
        this.renderer = renderer;
    }

    @Override
    public PageResponse<MinutesView> list(Pageable pageable) {
        Page<MeetingMinutes> page = repository.findAll(pageable);
        return PageResponse.from(page, page.getContent().stream().map(this::toView).toList());
    }

    @Override
    public MinutesView get(Long id) {
        return toView(getOrThrow(id));
    }

    @Override
    public MinutesView create(MinutesCommand command) {
        Meeting meeting = getMeetingOrThrow(command.meetingId());
        Instant now = Instant.now();
        MeetingMinutes minutes = new MeetingMinutes(
                null, TenantContext.get(), command.meetingId(), nextNumero(), command.fin(),
                command.president(), command.secretaire(), command.presents(), command.absents(),
                command.points(), command.divers(), command.signatureSecretaire(), command.signaturePresident(),
                now, now);
        return toView(repository.save(minutes), meeting);
    }

    @Override
    public MinutesView update(Long id, MinutesCommand command) {
        MeetingMinutes existing = getOrThrow(id);
        Meeting meeting = getMeetingOrThrow(command.meetingId());
        MeetingMinutes updated = new MeetingMinutes(
                existing.id(), existing.tenantId(), command.meetingId(), existing.numero(), command.fin(),
                command.president(), command.secretaire(), command.presents(), command.absents(),
                command.points(), command.divers(), command.signatureSecretaire(), command.signaturePresident(),
                existing.createdAt(), Instant.now());
        return toView(repository.save(updated), meeting);
    }

    @Override
    public void delete(Long id) {
        getOrThrow(id);
        repository.deleteById(id);
    }

    @Override
    public byte[] generatePdf(Long id) {
        MeetingMinutes minutes = getOrThrow(id);
        Meeting meeting = getMeetingOrThrow(minutes.meetingId());
        Tenant organization = tenantSettingsUseCases.getCurrent();
        OrganizationLogo logo = tenantSettingsUseCases.getLogo(minutes.tenantId());
        ZonedDateTime scheduled = meeting.scheduledAt().atZone(ZONE);
        return renderer.render(new MinutesPdfView(
                minutes, meeting.title(), scheduled.toLocalDate(), scheduled.toLocalTime(), meeting.location(),
                organization.ministryName(), organization.serviceName(),
                logo != null ? logo.content() : null, logo != null ? logo.contentType() : null));
    }

    private MeetingMinutes getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Procès-verbal", id));
    }

    private Meeting getMeetingOrThrow(Long meetingId) {
        return meetingRepository.findById(meetingId).orElseThrow(() -> NotFoundException.of("Réunion", meetingId));
    }

    /** Format {@code AAAA/NNN}, séquentiel par tenant et par année — jamais saisi par l'utilisateur. */
    private String nextNumero() {
        int year = ZonedDateTime.now(ZONE).getYear();
        long count = repository.countCreatedInYear(year);
        return year + "/" + String.format("%03d", count + 1);
    }

    private MinutesView toView(MeetingMinutes minutes) {
        return toView(minutes, getMeetingOrThrow(minutes.meetingId()));
    }

    private MinutesView toView(MeetingMinutes minutes, Meeting meeting) {
        ZonedDateTime scheduled = meeting.scheduledAt().atZone(ZONE);
        LocalDate date = scheduled.toLocalDate();
        LocalTime debut = scheduled.toLocalTime();
        return new MinutesView(
                minutes.id(), minutes.meetingId(), meeting.title(), minutes.numero(), date, debut, minutes.fin(),
                meeting.title(), meeting.location(), minutes.president(), minutes.secretaire(), minutes.presents(),
                minutes.absents(), minutes.points(), minutes.divers(), minutes.signatureSecretaire(),
                minutes.signaturePresident(), minutes.createdAt(), minutes.updatedAt());
    }
}
