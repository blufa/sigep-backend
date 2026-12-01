package gn.departement.sigep.businesscards.application.port.out;

/** Modèle de présentation de la carte de visite, assemblé par le service à partir de
 * l'employé/poste/organisation. */
public record BusinessCardView(
        String fullName,
        /** Fonction occupée au service (ex. "Directeur Général Adjoint"). */
        String positionTitle,
        /** Titre professionnel/académique (ex. "Architecte") — {@code null}/vide si non renseigné. */
        String profession,
        String phone,
        /** Second numéro — {@code null}/vide si non renseigné (pas de 2e ligne TÉL.). */
        String phone2,
        /** {@code null}/vide si non renseigné — la ligne E-MAIL du verso est alors omise. */
        String email,
        String ministryName,
        String serviceName
) {
}
