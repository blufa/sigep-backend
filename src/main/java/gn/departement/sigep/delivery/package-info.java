/**
 * Module delivery : bons de livraison d'équipements (SORTIE du module stock vers une destination,
 * typiquement une école/DPE/DCE), avec un jeton de confirmation unique porté par un QR code —
 * permet au directeur de l'école destinataire (sans compte SIGEP) de confirmer la réception,
 * signer électroniquement, et signaler un écart (quantité reçue ≠ expédiée), preuve opposable
 * contre les pertes/détournements lors de l'acheminement (voir CAHIER-DES-CHARGES-NOUVEAUX-MODULES.md,
 * module 2, étapes 3-4).
 */
@org.springframework.modulith.ApplicationModule
package gn.departement.sigep.delivery;
