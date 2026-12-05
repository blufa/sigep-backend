package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.KeyFigure;

import java.util.List;

public interface KeyFigureUseCases {

    KeyFigure create(CreateKeyFigureCommand command);

    KeyFigure update(Long id, CreateKeyFigureCommand command);

    /** Triés par {@code sortOrder} — liste courte affichée telle quelle sur l'Accueil du site
     * vitrine, pas besoin de pagination. */
    List<KeyFigure> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister, voir
     * {@code TenantSettingsUseCases#getPublic}. */
    List<KeyFigure> listPublic();

    void delete(Long id);

    record CreateKeyFigureCommand(String label, String value, int sortOrder) {
    }
}
