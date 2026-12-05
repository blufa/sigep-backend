package gn.departement.sigep.content.adapters.in.web.dto;

import gn.departement.sigep.content.domain.KeyFigure;

public record KeyFigureResponse(Long id, String label, String value, int sortOrder) {

    public static KeyFigureResponse from(KeyFigure keyFigure) {
        return new KeyFigureResponse(keyFigure.id(), keyFigure.label(), keyFigure.value(), keyFigure.sortOrder());
    }
}
