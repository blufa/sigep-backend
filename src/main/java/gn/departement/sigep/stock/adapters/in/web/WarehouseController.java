package gn.departement.sigep.stock.adapters.in.web;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.stock.adapters.in.web.dto.WarehouseRequest;
import gn.departement.sigep.stock.adapters.in.web.dto.WarehouseResponse;
import gn.departement.sigep.stock.application.port.in.WarehouseUseCases;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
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
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseUseCases useCases;

    public WarehouseController(WarehouseUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping
    public PageResponse<WarehouseResponse> list(Pageable pageable) {
        PageResponse<gn.departement.sigep.stock.domain.Warehouse> page = useCases.list(pageable);
        return new PageResponse<>(
                page.items().stream().map(WarehouseResponse::from).toList(),
                page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    @GetMapping("/{id}")
    public WarehouseResponse get(@PathVariable Long id) {
        return WarehouseResponse.from(useCases.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public WarehouseResponse create(@Valid @RequestBody WarehouseRequest request) {
        var initialStock = request.initialStock() == null ? null : request.initialStock().stream()
                .map(line -> new WarehouseUseCases.InitialStockLine(line.itemId(), line.quantity()))
                .toList();
        return WarehouseResponse.from(useCases.create(
                new WarehouseUseCases.CreateWarehouseCommand(request.name(), request.location(), initialStock)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public WarehouseResponse update(@PathVariable Long id, @Valid @RequestBody WarehouseRequest request) {
        return WarehouseResponse.from(useCases.update(id,
                new WarehouseUseCases.UpdateWarehouseCommand(request.name(), request.location(), request.active())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
