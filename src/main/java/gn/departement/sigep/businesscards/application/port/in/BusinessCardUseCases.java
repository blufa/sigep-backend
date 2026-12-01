package gn.departement.sigep.businesscards.application.port.in;

import gn.departement.sigep.businesscards.application.port.out.BusinessCardView;

import java.util.List;

public interface BusinessCardUseCases {

    BusinessCardView getCardView(Long employeeId);

    byte[] generateCardPdf(Long employeeId);

    byte[] generateSheetPdf(List<Long> employeeIds);
}
