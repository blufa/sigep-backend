package gn.departement.sigep.businesscards.adapters.in.web;

import gn.departement.sigep.businesscards.adapters.in.web.dto.BusinessCardSettingsRequest;
import gn.departement.sigep.businesscards.adapters.in.web.dto.BusinessCardSettingsResponse;
import gn.departement.sigep.businesscards.adapters.in.web.dto.BusinessCardSheetRequest;
import gn.departement.sigep.businesscards.application.port.in.BusinessCardUseCases;
import gn.departement.sigep.businesscards.application.port.out.BusinessCardView;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BusinessCardController {

    private final BusinessCardUseCases useCases;

    public BusinessCardController(BusinessCardUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/employees/{employeeId}/business-card/card")
    public BusinessCardView cardView(@PathVariable Long employeeId) {
        return useCases.getCardView(employeeId);
    }

    @GetMapping("/api/employees/{employeeId}/business-card")
    public ResponseEntity<byte[]> downloadCard(@PathVariable Long employeeId) {
        byte[] pdf = useCases.generateCardPdf(employeeId);
        return pdfResponse(pdf, "carte-visite-" + employeeId + ".pdf");
    }

    @PostMapping("/api/business-cards/sheet")
    public ResponseEntity<byte[]> downloadSheet(@Valid @RequestBody BusinessCardSheetRequest request) {
        byte[] pdf = useCases.generateSheetPdf(request.employeeIds());
        return pdfResponse(pdf, "planche-cartes-visite.pdf");
    }

    @PostMapping("/api/business-cards/sheet/cards")
    public java.util.List<BusinessCardView> sheetCardViews(@Valid @RequestBody BusinessCardSheetRequest request) {
        return request.employeeIds().stream().map(useCases::getCardView).toList();
    }

    @GetMapping("/api/employees/{employeeId}/business-card/settings")
    public BusinessCardSettingsResponse getSettings(@PathVariable Long employeeId) {
        return BusinessCardSettingsResponse.from(useCases.getSettings(employeeId));
    }

    @PutMapping("/api/employees/{employeeId}/business-card/settings")
    public BusinessCardSettingsResponse updateSettings(
            @PathVariable Long employeeId, @Valid @RequestBody BusinessCardSettingsRequest request) {
        return BusinessCardSettingsResponse.from(
                useCases.updateSettings(employeeId, request.showQrCode(), request.showWatermark(), request.customLogoAssetId()));
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdf);
    }
}
