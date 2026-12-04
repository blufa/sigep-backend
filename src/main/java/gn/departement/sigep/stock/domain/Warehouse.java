package gn.departement.sigep.stock.domain;

public record Warehouse(
        Long id,
        Long tenantId,
        String name,
        String location,
        boolean active
) {
}
