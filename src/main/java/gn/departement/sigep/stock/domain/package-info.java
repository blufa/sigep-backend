/** Modèle de domaine du module stock, exposé aux autres modules (delivery, qui référence
 * {@code StockItem}, {@code Warehouse} et {@code MovementDirection} via les ports entrants). */
@org.springframework.modulith.NamedInterface("domain")
package gn.departement.sigep.stock.domain;
