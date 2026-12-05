package gn.departement.sigep.content.application.port.in;

import gn.departement.sigep.content.domain.Project;
import gn.departement.sigep.content.domain.ProjectStatus;

import java.util.List;

public interface ProjectUseCases {

    Project create(CreateProjectCommand command);

    Project update(Long id, CreateProjectCommand command);

    List<Project> list();

    /** Accès public (sans authentification) — résout le tenant "public" avant de lister. */
    List<Project> listPublic();

    /** Accès public (sans authentification) — détail d'un projet par son identifiant. */
    Project getPublic(Long id);

    void delete(Long id);

    record CreateProjectCommand(
            String title, String category, String region, ProjectStatus status, String description,
            Long beforePhotoAssetId, Long afterPhotoAssetId, String funding, String contractor,
            String beneficiaries, String location, int sortOrder) {
    }
}
