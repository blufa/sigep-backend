package gn.departement.sigep.minutes.application.service;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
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

@Service
public class MinutesService implements MinutesUseCases {

    private final MinutesRepository repository;
    private final TenantSettingsUseCases tenantSettingsUseCases;
    private final MinutesPdfRenderer renderer;

    public MinutesService(
            MinutesRepository repository, TenantSettingsUseCases tenantSettingsUseCases, MinutesPdfRenderer renderer) {
        this.repository = repository;
        this.tenantSettingsUseCases = tenantSettingsUseCases;
        this.renderer = renderer;
    }

    @Override
    public PageResponse<MeetingMinutes> list(Pageable pageable) {
        Page<MeetingMinutes> page = repository.findAll(pageable);
        return PageResponse.from(page);
    }

    @Override
    public MeetingMinutes get(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Procès-verbal", id));
    }

    @Override
    public MeetingMinutes create(MinutesCommand command) {
        Instant now = Instant.now();
        MeetingMinutes minutes = new MeetingMinutes(
                null, TenantContext.get(), command.numero(), command.date(), command.debut(), command.fin(),
                command.objet(), command.lieu(), command.president(), command.secretaire(),
                command.presents(), command.absents(), command.points(), command.divers(),
                command.signatureSecretaire(), command.signaturePresident(), now, now);
        return repository.save(minutes);
    }

    @Override
    public MeetingMinutes update(Long id, MinutesCommand command) {
        MeetingMinutes existing = get(id);
        MeetingMinutes updated = new MeetingMinutes(
                existing.id(), existing.tenantId(), command.numero(), command.date(), command.debut(), command.fin(),
                command.objet(), command.lieu(), command.president(), command.secretaire(),
                command.presents(), command.absents(), command.points(), command.divers(),
                command.signatureSecretaire(), command.signaturePresident(), existing.createdAt(), Instant.now());
        return repository.save(updated);
    }

    @Override
    public void delete(Long id) {
        get(id);
        repository.deleteById(id);
    }

    @Override
    public byte[] generatePdf(Long id) {
        MeetingMinutes minutes = get(id);
        Tenant organization = tenantSettingsUseCases.getCurrent();
        OrganizationLogo logo = tenantSettingsUseCases.getLogo(minutes.tenantId());
        return renderer.render(new MinutesPdfView(
                minutes, organization.ministryName(), organization.serviceName(),
                logo != null ? logo.content() : null, logo != null ? logo.contentType() : null));
    }
}
