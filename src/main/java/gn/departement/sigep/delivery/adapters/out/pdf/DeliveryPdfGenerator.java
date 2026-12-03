package gn.departement.sigep.delivery.adapters.out.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import gn.departement.sigep.common.pdf.QrCodeGenerator;
import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.DeliveryView;
import gn.departement.sigep.delivery.application.port.in.DeliveryUseCases.LineView;
import gn.departement.sigep.delivery.application.port.out.DeliveryPdfRenderer;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Bon de livraison, format A4 — QR encodant l'URL publique de confirmation ({@code
 * DeliveryView#publicUrl}, scannable directement par le téléphone du directeur d'école
 * destinataire, sans application dédiée, contrairement au QR du badge qui n'encode qu'un jeton nu).
 */
@Component
public class DeliveryPdfGenerator implements DeliveryPdfRenderer {

    private static final Color INK = new Color(0x14, 0x1a, 0x22);
    private static final Color MUTED = new Color(0x5b, 0x66, 0x70);
    private static final Color BORDER = new Color(0xd6, 0xd2, 0xc6);
    private static final Color ACCENT = new Color(0x1f, 0x3a, 0x5f);

    private final QrCodeGenerator qrCodeGenerator;

    public DeliveryPdfGenerator(QrCodeGenerator qrCodeGenerator) {
        this.qrCodeGenerator = qrCodeGenerator;
    }

    @Override
    public byte[] render(DeliveryView view) {
        try {
            Document document = new Document(PageSize.A4, 36f, 36f, 36f, 36f);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(header(view));
            document.add(infoTable(view));
            document.add(linesTable(view));
            document.add(signatureZone());

            document.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Impossible de générer le PDF du bon de livraison", e);
        }
    }

    private PdfPTable header(DeliveryView view) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 1.2f});
        table.setSpacingAfter(16f);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        Paragraph title = new Paragraph("BON DE LIVRAISON", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f, INK));
        title.setSpacingAfter(4f);
        titleCell.addElement(title);
        titleCell.addElement(new Paragraph("N° " + view.id(), FontFactory.getFont(FontFactory.HELVETICA, 10f, MUTED)));
        table.addCell(titleCell);

        Image qr = qrCodeGenerator.generatePdfImage(view.publicUrl(), 220);
        qr.scaleToFit(80f, 80f);
        PdfPCell qrCell = new PdfPCell(qr, false);
        qrCell.setBorder(Rectangle.NO_BORDER);
        qrCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(qrCell);

        return table;
    }

    private PdfPTable infoTable(DeliveryView view) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 1f});
        table.setSpacingAfter(16f);
        table.getDefaultCell().setBorder(Rectangle.BOX);
        table.getDefaultCell().setBorderColor(BORDER);

        infoCell(table, "Entrepôt d'origine", view.warehouseName());
        infoCell(table, "Date d'édition", dateLong());
        infoCell(table, "Destination", view.destinationName());
        infoCell(table, "Contact destinataire", nullToDash(view.destinationContact()));
        infoCell(table, "Téléphone", nullToDash(view.destinationPhone()));
        infoCell(table, "Statut", statusLabel(view));
        return table;
    }

    private void infoCell(PdfPTable table, String label, String value) {
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA, 9f, MUTED);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, INK);
        PdfPCell cell = new PdfPCell();
        cell.setBorderColor(BORDER);
        cell.setPadding(7f);
        Paragraph p = new Paragraph(label.toUpperCase(Locale.FRENCH), labelFont);
        p.setSpacingAfter(2f);
        cell.addElement(p);
        cell.addElement(new Paragraph(value != null ? value : "", valueFont));
        table.addCell(cell);
    }

    private PdfPTable linesTable(DeliveryView view) {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 1f, 1f, 1f});
        table.setSpacingAfter(20f);

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f, Color.WHITE);
        for (String label : new String[]{"Article", "Unité", "Qté expédiée", "Qté reçue"}) {
            PdfPCell cell = new PdfPCell(new Phrase(label, headFont));
            cell.setBackgroundColor(ACCENT);
            cell.setBorderColor(ACCENT);
            cell.setPadding(6f);
            table.addCell(cell);
        }
        table.setHeaderRows(1);

        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, INK);
        Font mutedFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, MUTED);
        for (LineView line : view.lines()) {
            addCell(table, line.itemName(), cellFont);
            addCell(table, line.itemUnit() != null ? line.itemUnit() : "—", mutedFont);
            addCell(table, String.valueOf(line.quantityShipped()), cellFont);
            addCell(table, line.quantityReceived() != null ? String.valueOf(line.quantityReceived()) : "—", mutedFont);
        }
        return table;
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(BORDER);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private Paragraph signatureZone() {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 9f, MUTED);
        Paragraph p = new Paragraph(
                "À faire signer par le directeur de l'établissement destinataire à la réception — en scannant le "
                        + "QR ci-dessus avec son téléphone, qui ouvre une page de confirmation en ligne (quantités "
                        + "reçues + signature électronique).", font);
        p.setSpacingBefore(10f);
        return p;
    }

    private String statusLabel(DeliveryView view) {
        return switch (view.status()) {
            case EN_TRANSIT -> "En transit";
            case CONFIRMEE -> "Confirmée";
            case ECART_SIGNALE -> "Écart signalé";
        };
    }

    private String dateLong() {
        return java.time.LocalDate.now(ZoneId.of("Africa/Conakry")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String nullToDash(String value) {
        return value != null && !value.isBlank() ? value : "—";
    }
}
