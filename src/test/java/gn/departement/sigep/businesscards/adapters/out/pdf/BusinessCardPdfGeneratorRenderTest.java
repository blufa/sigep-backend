package gn.departement.sigep.businesscards.adapters.out.pdf;

import gn.departement.sigep.businesscards.application.port.out.BusinessCardView;
import gn.departement.sigep.common.pdf.QrCodeGenerator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.FileOutputStream;
import java.io.IOException;
@Disabled
class BusinessCardPdfGeneratorRenderTest {

    @Test
    void renderSampleCard() throws IOException {
        BusinessCardPdfGenerator generator = new BusinessCardPdfGenerator(new QrCodeGenerator());
        BusinessCardView card = new BusinessCardView(
                "Mamadou Alpha Doumbouya",
                "Directeur Général Adjoint",
                "Ingénieur en Génie Civil",
                "+224 622 00 00 00",
                "+224 655 11 11 11",
                "dga@sniesm.gov.gn",
                "Ministère de l'Éducation Nationale, de l'Alphabétisation, de l'Enseignement Technique et de la Formation Professionnelle",
                "Service National des Infrastructures, Equipements Scolaires et Maintenance",
                true,
                true,
                null
        );
        byte[] pdf = generator.renderSingle(card);
        try (FileOutputStream out = new FileOutputStream("/tmp/bcardtest/card-fix3.pdf")) {
            out.write(pdf);
        }
    }
}
