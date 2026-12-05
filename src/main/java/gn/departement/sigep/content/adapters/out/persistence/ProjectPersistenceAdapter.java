package gn.departement.sigep.content.adapters.out.persistence;

import gn.departement.sigep.content.application.port.out.ProjectRepository;
import gn.departement.sigep.content.domain.Project;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class ProjectPersistenceAdapter implements ProjectRepository {

    private final ProjectJpaRepository jpaRepository;
    private final ProjectMapper mapper;

    ProjectPersistenceAdapter(ProjectJpaRepository jpaRepository, ProjectMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Project save(Project project) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(project)));
    }

    @Override
    public Optional<Project> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Project> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
