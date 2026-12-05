package gn.departement.sigep.content.domain;

/** Un "chiffre clé" affiché sur l'Accueil du site vitrine (ex. "120 écoles construites"). */
public record KeyFigure(Long id, Long tenantId, String label, String value, int sortOrder) {
}
