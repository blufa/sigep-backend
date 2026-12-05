package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.Partner;

import java.util.List;

public interface PartnerUseCases {

    Partner create(CreatePartnerCommand command);

    Partner update(Long id, CreatePartnerCommand command);

    List<Partner> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<Partner> listPublic();

    void delete(Long id);

    record CreatePartnerCommand(String name, Long logoAssetId, int sortOrder) {
    }
}
