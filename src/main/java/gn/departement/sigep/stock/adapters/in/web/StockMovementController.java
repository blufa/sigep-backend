package gn.departement.sigep.stock.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.adapters.in.web.dto.StockMovementRequest;
import gn.departement.sigep.stock.adapters.in.web.dto.StockMovementResponse;
import gn.departement.sigep.stock.application.port.in.StockMovementUseCases;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementUseCases useCases;

    public StockMovementController(StockMovementUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<StockMovementResponse> list(
            @RequestParam(required = false) Long itemId,
            @RequestParam(required = false) Long warehouseId,
            Pageable pageable) {
        PageResponse<StockMovementUseCases.MovementView> page = useCases.list(itemId, warehouseId, pageable);
        return new PageResponse<>(
                page.items().stream().map(StockMovementResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @GetMapping("/current-stock")
    public int currentStock(@RequestParam Long itemId, @RequestParam(required = false) Long warehouseId) {
        return useCases.currentStock(itemId, warehouseId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public StockMovementResponse create(@Valid @RequestBody StockMovementRequest request) {
        return StockMovementResponse.from(useCases.create(new StockMovementUseCases.CreateMovementCommand(
                request.warehouseId(), request.itemId(), request.direction(), request.quantity(),
                request.movementDate(), request.reference(), request.note())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
