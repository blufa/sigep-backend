package gn.departement.sigep.minutes.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.minutes.adapters.in.web.dto.MinutesPointDto;
import gn.departement.sigep.minutes.adapters.in.web.dto.MinutesRequest;
import gn.departement.sigep.minutes.adapters.in.web.dto.MinutesResponse;
import gn.departement.sigep.minutes.application.port.in.MinutesUseCases;
import gn.departement.sigep.minutes.domain.MeetingMinutes;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/minutes")
@PreAuthorize("hasRole('ADMIN')")
public class MinutesController {

    private final MinutesUseCases useCases;

    public MinutesController(MinutesUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<MinutesResponse> list(Pageable pageable) {
        PageResponse<MeetingMinutes> page = useCases.list(pageable);
        return new PageResponse<>(
                page.items().stream().map(MinutesResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @GetMapping("/{id}")
    public MinutesResponse get(@PathVariable Long id) {
        return MinutesResponse.from(useCases.get(id));
    }

    @PostMapping
    public MinutesResponse create(@Valid @RequestBody MinutesRequest request) {
        return MinutesResponse.from(useCases.create(toCommand(request)));
    }

    @PutMapping("/{id}")
    public MinutesResponse update(@PathVariable Long id, @Valid @RequestBody MinutesRequest request) {
        return MinutesResponse.from(useCases.update(id, toCommand(request)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdf = useCases.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"pv-reunion-" + id + ".pdf\"")
                .body(pdf);
    }

    private MinutesUseCases.MinutesCommand toCommand(MinutesRequest request) {
        List<MinutesPointDto> points = request.points() != null ? request.points() : List.of();
        return new MinutesUseCases.MinutesCommand(
                request.numero(), request.date(), request.debut(), request.fin(), request.objet(), request.lieu(),
                request.president(), request.secretaire(),
                request.presents() != null ? request.presents() : List.of(),
                request.absents() != null ? request.absents() : List.of(),
                points.stream().map(MinutesPointDto::toDomain).toList(),
                request.divers(), request.signatureSecretaire(), request.signaturePresident());
    }
}
