package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.Document;

import java.time.LocalDate;

public record DocumentResponse(Long id, String title, String category, Long fileAssetId, LocalDate publishedAt) {

    public static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.id(), document.title(), document.category(), document.fileAssetId(),
                document.publishedAt());
    }
}
