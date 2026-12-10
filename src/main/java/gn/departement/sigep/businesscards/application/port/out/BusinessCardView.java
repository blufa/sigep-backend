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
        String serviceName,
        /** {@code false} masque le QR code du recto (demande du DG, qui n'en veut pas sur sa carte). */
        boolean showQrCode,
        /** {@code false} masque le filigrane du logo ministère au verso. */
        boolean showWatermark,
        /** Logo à afficher à la place du sigle SNIESM par défaut — {@code null} si l'employé garde
         * le sigle par défaut. */
        byte[] customLogo
) {
}
