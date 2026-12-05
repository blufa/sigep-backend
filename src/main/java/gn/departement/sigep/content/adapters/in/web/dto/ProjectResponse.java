package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.Project;
import gn.departement.sigep.content.domain.ProjectStatus;

public record ProjectResponse(
        Long id, String title, String category, String region, ProjectStatus status, String description,
        Long beforePhotoAssetId, Long afterPhotoAssetId, String funding, String contractor, String beneficiaries,
        String location, int sortOrder) {

    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.id(), project.title(), project.category(), project.region(), project.status(),
                project.description(), project.beforePhotoAssetId(), project.afterPhotoAssetId(), project.funding(),
                project.contractor(), project.beneficiaries(), project.location(), project.sortOrder());
    }
}
