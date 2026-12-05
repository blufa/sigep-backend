package gn.departement.sigep.content.application.port.out;

import gn.departement.sigep.content.domain.Project;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository {

    Project save(Project project);

    Optional<Project> findById(Long id);

    List<Project> findAllOrderBySortOrder();

    void deleteById(Long id);
}
