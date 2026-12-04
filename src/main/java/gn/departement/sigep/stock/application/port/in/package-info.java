/** Port entrant du module stock (StockItemUseCases, WarehouseUseCases, StockMovementUseCases),
 * exposé au module delivery : un bon de livraison est une SORTIE de stock vers une destination, et
 * doit valider/enrichir ses lignes depuis le référentiel articles/entrepôts. */
@org.springframework.modulith.NamedInterface("port.in")
package gn.departement.sigep.stock.application.port.in;
