package gn.departement.sigep.businesscards.application.service;

import gn.departement.sigep.businesscards.application.port.in.BusinessCardUseCases;
import gn.departement.sigep.businesscards.application.port.out.BusinessCardRenderer;
import gn.departement.sigep.businesscards.application.port.out.BusinessCardSettingsRepository;
import gn.departement.sigep.businesscards.application.port.out.BusinessCardView;
import gn.departement.sigep.businesscards.domain.BusinessCardSettings;
import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.common.exception.NotFoundException;
import gn.departement.sigep.content.application.port.in.ContentAssetUseCases;
import gn.departement.sigep.platform.application.port.in.TenantSettingsUseCases;
import gn.departement.sigep.staff.application.port.out.EmployeeRepository;
import gn.departement.sigep.staff.application.port.out.PositionRepository;
import gn.departement.sigep.staff.domain.Employee;
import gn.departement.sigep.staff.domain.Position;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessCardService implements BusinessCardUseCases {

    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;
    private final TenantSettingsUseCases tenantSettingsUseCases;
    private final BusinessCardRenderer renderer;
    private final BusinessCardSettingsRepository settingsRepository;
    private final ContentAssetUseCases contentAssetUseCases;

    public BusinessCardService(
            EmployeeRepository employeeRepository,
            PositionRepository positionRepository,
            TenantSettingsUseCases tenantSettingsUseCases,
            BusinessCardRenderer renderer,
            BusinessCardSettingsRepository settingsRepository,
            ContentAssetUseCases contentAssetUseCases) {
        this.employeeRepository = employeeRepository;
        this.positionRepository = positionRepository;
        this.tenantSettingsUseCases = tenantSettingsUseCases;
        this.renderer = renderer;
        this.settingsRepository = settingsRepository;
        this.contentAssetUseCases = contentAssetUseCases;
    }

    @Override
    public BusinessCardView getCardView(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> NotFoundException.of("Employé", employeeId));
        return toView(employee);
    }

    @Override
    public byte[] generateCardPdf(Long employeeId) {
        return renderer.renderSingle(getCardView(employeeId));
    }

    @Override
    public byte[] generateSheetPdf(List<Long> employeeIds) {
        List<BusinessCardView> cards = employeeIds.stream().map(this::getCardView).toList();
        return renderer.renderSheet(cards);
    }

    private BusinessCardView toView(Employee employee) {
        String positionTitle = employee.positionId() != null
                ? positionRepository.findById(employee.positionId()).map(Position::title).orElse(null)
                : null;
        var organization = tenantSettingsUseCases.getCurrent();
        BusinessCardSettings settings = getSettings(employee.id());
        byte[] customLogo = settings.customLogoAssetId() != null
                ? contentAssetUseCases.get(settings.customLogoAssetId()).content()
                : null;
        return new BusinessCardView(
                employee.firstName() + " " + employee.lastName(),
                positionTitle,
                employee.profession(),
                employee.phone(),
                employee.phone2(),
                employee.email(),
                organization.ministryName(),
                organization.serviceName(),
                settings.showQrCode(),
                settings.showWatermark(),
                customLogo
        );
    }

    @Override
    public BusinessCardSettings getSettings(Long employeeId) {
        return settingsRepository.findByEmployeeId(employeeId).orElseGet(() -> defaultSettings(employeeId));
    }

    @Override
    public BusinessCardSettings updateSettings(Long employeeId, boolean showQrCode, boolean showWatermark, Long customLogoAssetId) {
        employeeRepository.findById(employeeId).orElseThrow(() -> NotFoundException.of("Employé", employeeId));
        Long existingId = settingsRepository.findByEmployeeId(employeeId).map(BusinessCardSettings::id).orElse(null);
        BusinessCardSettings toSave = new BusinessCardSettings(
                existingId, TenantContext.get(), employeeId, showQrCode, showWatermark, customLogoAssetId);
        return settingsRepository.save(toSave);
    }

    private BusinessCardSettings defaultSettings(Long employeeId) {
        return new BusinessCardSettings(null, TenantContext.get(), employeeId, true, true, null);
    }
}
