package gn.departement.sigep.staff.application.port.in;

import gn.departement.sigep.common.PageResponse;
import gn.departement.sigep.staff.domain.Employee;
import gn.departement.sigep.staff.domain.EmployeePhoto;
import gn.departement.sigep.staff.domain.Genre;
import org.springframework.data.domain.Pageable;

public interface EmployeeUseCases {

    Employee create(CreateEmployeeCommand command);

    Employee update(Long id, UpdateEmployeeCommand command);

    /** Supprime définitivement l'employé — rejeté (voir {@code BusinessRuleException}) si des
     * pointages, badges, missions ou réunions lui sont liés ; désactiver (voir {@link #update}
     * avec {@code active=false}) est alors la bonne alternative pour préserver l'historique. */
    void delete(Long id);

    Employee get(Long id);

    /** @param query recherche par matricule/nom/prénom/téléphone — {@code null} ou vide pour lister
     *               tous les employés sans filtre. */
    PageResponse<Employee> list(String query, Pageable pageable);

    void uploadPhoto(Long id, byte[] content, String contentType);

    EmployeePhoto getPhoto(Long id);

    byte[] generateReportPdf();

    record CreateEmployeeCommand(
            String matricule,
            String lastName,
            String firstName,
            String hierarchie,
            Genre genre,
            Long positionId,
            String phone,
            String phone2,
            String city,
            String email,
            String profession
    ) {
    }

    record UpdateEmployeeCommand(
            String matricule,
            String lastName,
            String firstName,
            String hierarchie,
            Genre genre,
            Long positionId,
            String phone,
            String phone2,
            String city,
            String email,
            String profession,
            boolean active,
            /** {@code true} pour exclure l'employé du SMS automatique d'absence — voir
             * {@code AbsenceSmsNotificationScheduler} (ex. agent de terrain régulièrement hors bureau). */
            boolean absenceSmsExcluded
    ) {
    }
}
