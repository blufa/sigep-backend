package gn.departement.sigep.stock.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.adapters.in.web.dto.StockItemLabelSheetRequest;
import gn.departement.sigep.stock.adapters.in.web.dto.StockItemRequest;
import gn.departement.sigep.stock.adapters.in.web.dto.StockItemResponse;
import gn.departement.sigep.stock.application.port.in.StockItemUseCases;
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

@RestController
@RequestMapping("/api/stock-items")
public class StockItemController {

    private final StockItemUseCases useCases;

    public StockItemController(StockItemUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<StockItemResponse> list(Pageable pageable) {
        PageResponse<gn.departement.sigep.stock.domain.StockItem> page = useCases.list(pageable);
        return new PageResponse<>(
                page.items().stream().map(StockItemResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @GetMapping("/{id}")
    public StockItemResponse get(@PathVariable Long id) {
        return StockItemResponse.from(useCases.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public StockItemResponse create(@Valid @RequestBody StockItemRequest request) {
        return StockItemResponse.from(useCases.create(
                new StockItemUseCases.CreateStockItemCommand(
                        request.name(), request.category(), request.unit(),
                        request.packageLabel(), request.packageQuantity())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StockItemResponse update(@PathVariable Long id, @Valid @RequestBody StockItemRequest request) {
        return StockItemResponse.from(useCases.update(id,
                new StockItemUseCases.UpdateStockItemCommand(
                        request.name(), request.category(), request.unit(),
                        request.packageLabel(), request.packageQuantity(), request.active())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }

    @GetMapping("/{id}/label")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> label(@PathVariable Long id) {
        return pdfResponse(useCases.generateLabelPdf(id), "etiquette-article-" + id + ".pdf");
    }

    @PostMapping("/labels/sheet")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> labelSheet(@Valid @RequestBody StockItemLabelSheetRequest request) {
        return pdfResponse(useCases.generateLabelSheetPdf(request.itemIds()), "planche-etiquettes-articles.pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(pdf);
    }
}
