package gn.departement.sigep.minutes.application.port.out;

public interface MinutesPdfRenderer {

    byte[] render(MinutesPdfView view);
}
