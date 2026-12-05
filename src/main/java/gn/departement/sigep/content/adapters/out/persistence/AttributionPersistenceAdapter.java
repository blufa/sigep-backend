package gn.departement.sigep.content.adapters.out.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import gn.departement.sigep.content.application.port.out.AttributionRepository;
import gn.departement.sigep.content.domain.Attribution;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Les points-clés (liste de courtes chaînes) sont stockés en JSON dans une seule colonne plutôt
 * que dans une table enfant — pas de requête dessus, pas besoin de plus qu'une (dé)sérialisation
 * simple à l'entrée/sortie. */
@Component
class AttributionPersistenceAdapter implements AttributionRepository {

    // Instancié directement plutôt qu'injecté : sur cette version de Spring Boot, le classpath
    // contient à la fois com.fasterxml.jackson.databind.ObjectMapper (2.x) et
    // tools.jackson.databind.ObjectMapper (Jackson 3, nouveau défaut) — le bean auto-configuré de
    // Spring n'est pas garanti être du bon type pour une injection directe (voir mémoire Spring
    // Boot 4.1.2 quirks).
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final AttributionJpaRepository jpaRepository;

    AttributionPersistenceAdapter(AttributionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Attribution save(Attribution attribution) {
        AttributionJpaEntity entity = new AttributionJpaEntity();
        entity.setId(attribution.id());
        entity.setTenantId(attribution.tenantId());
        entity.setSortOrder(attribution.sortOrder());
        entity.setTitle(attribution.title());
        entity.setDescription(attribution.description());
        entity.setKeyPointsJson(toJson(attribution.keyPoints()));
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Attribution> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Attribution> findAllOrderBySortOrder() {
        return jpaRepository.findAllByOrderBySortOrderAsc().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private Attribution toDomain(AttributionJpaEntity entity) {
        return new Attribution(
                entity.getId(), entity.getTenantId(), entity.getSortOrder(), entity.getTitle(), entity.getDescription(),
                fromJson(entity.getKeyPointsJson()));
    }

    private String toJson(List<String> keyPoints) {
        try {
            return objectMapper.writeValueAsString(keyPoints != null ? keyPoints : List.of());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible de sérialiser les points-clés de la attribution", e);
        }
    }

    private List<String> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible de désérialiser les points-clés de la attribution", e);
        }
    }
}
