package gn.departement.sigep.minutes.domain;

/** Point de l'ordre du jour — {@code decision} vide si le point n'a donné lieu à aucune décision. */
public record MinutesPoint(String titre, String discussion, String decision) {
}
