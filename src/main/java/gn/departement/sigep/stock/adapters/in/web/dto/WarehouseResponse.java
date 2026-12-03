package gn.departement.sigep.stock.adapters.in.web.dto;

import gn.departement.sigep.stock.domain.Warehouse;

public record WarehouseResponse(
        Long id,
        String name,
        String location,
        boolean active
) {

    public static WarehouseResponse from(Warehouse warehouse) {
        return new WarehouseResponse(warehouse.id(), warehouse.name(), warehouse.location(), warehouse.active());
    }
}
