package gn.departement.sigep.delivery.application.port.out;

import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.DeliveryView;

public interface DeliveryPdfRenderer {

    byte[] render(DeliveryView view);
}
