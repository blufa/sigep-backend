package gn.departement.sigep.businesscards.application.port.out;

import java.util.List;

public interface BusinessCardRenderer {

    /** Carte unique au format exact (85×55mm), recto puis verso (2 pages). */
    byte[] renderSingle(BusinessCardView card);

    /** Planche A4 (2 colonnes × 5 lignes = 10 cartes/page, voir DIMENSION BADGE.pdf), rectos puis
     * versos (mêmes positions sur des pages séparées). */
    byte[] renderSheet(List<BusinessCardView> cards);
}
