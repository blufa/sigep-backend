package gn.departement.sigep.content.domain;

/** Clé des textes narratifs éditables du site vitrine — un seul paragraphe markdown par clé et par
 * tenant (voir {@link SitePage}). Liste volontairement ouverte à compléter au fil de la
 * construction des pages du site (ajouter une valeur ici n'impose aucune migration, stocké en
 * texte libre côté base, voir {@code SitePageJpaEntity}). */
public enum PageKey {
    ACCUEIL_QUI_SOMMES_NOUS,
    ACCUEIL_MESSAGE_DIRECTEUR,
    A_PROPOS_HISTORIQUE,
    A_PROPOS_VISION_MISSION,
    A_PROPOS_MESSAGE_DIRECTEUR,
    INFRASTRUCTURES_INTRO,
    EQUIPEMENTS_INTRO,
    MAINTENANCE_INTRO,
    CONTACT_INFOS
}
