package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.Attribution;

import java.util.List;

public interface AttributionUseCases {

    Attribution create(CreateAttributionCommand command);

    Attribution update(Long id, CreateAttributionCommand command);

    /** Triées par {@code sortOrder}. */
    List<Attribution> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<Attribution> listPublic();

    void delete(Long id);

    record CreateAttributionCommand(int sortOrder, String title, String description, List<String> keyPoints) {
    }
}
