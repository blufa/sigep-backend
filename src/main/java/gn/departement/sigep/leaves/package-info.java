/**
 * Module leaves : demandes de congé d'un employé, soumises à validation du DG (PENDING → APPROVED/
 * REJECTED). Un congé approuvé ne doit pas être compté absent par le module attendance pendant sa
 * période (voir {@code LeaveUseCases#isOnApprovedLeave}, consommé par
 * {@code gn.departement.sigep.attendance}) — même comportement que le module missions.
 */
@org.springframework.modulith.ApplicationModule
package gn.departement.sigep.leaves;
