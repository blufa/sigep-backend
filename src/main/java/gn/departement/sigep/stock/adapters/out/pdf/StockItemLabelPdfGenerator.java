package gn.departement.sigep.stock.adapters.out.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import gn.departement.sigep.common.pdf.QrCodeGenerator;
import gn.departement.sigep.stock.application.port.out.StockItemLabelRenderer;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Étiquette article, petit format carré, à imprimer et coller en entrepôt — contrairement au QR du
 * bon de livraison (jeton à usage limité), le lien encodé ici est permanent : il ouvre le formulaire
 * de mouvement de stock de l'appli, déjà pré-rempli avec cet article (voir {@code
 * StockItemService#generateLabelPdf}), pour que chaque entrée/sortie physique soit saisie sur place
 * plutôt que reconstituée de mémoire plus tard — limite les oublis et les écarts inventaire/stock
 * théorique à l'origine des détournements.
 */
@Component
public class StockItemLabelPdfGenerator implements StockItemLabelRenderer {

    private static final float MM = 2.83465f;
    private static final float LABEL_SIZE = 65f * MM;
    private static final int SHEET_COLUMNS = 3;
    private static final float SHEET_MARGIN = 10f * MM;
    private static final float SHEET_GAP = 6f * MM;

    private static final Color NAVY = new Color(0x0F, 0x2A, 0x5C);
    private static final Color MUTED = new Color(0x5a, 0x67, 0x82);
    private static final Color BORDER = new Color(0xc3, 0xcb, 0xdc);
    private static final String DEFAULT_SERVICE_NAME = "SNIESM";

    private final QrCodeGenerator qrCodeGenerator;

    public StockItemLabelPdfGenerator(QrCodeGenerator qrCodeGenerator) {
        this.qrCodeGenerator = qrCodeGenerator;
    }

    @Override
    public byte[] renderSingle(StockItemLabelView view, OrganizationLogo logo) {
        try {
            Document document = new Document(new com.lowagie.text.Rectangle(LABEL_SIZE, LABEL_SIZE), 0, 0, 0, 0);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();
            PdfPTable table = new PdfPTable(1);
            table.setTotalWidth(LABEL_SIZE);
            table.setLockedWidth(true);
            table.addCell(labelCell(view, logo, LABEL_SIZE));
            table.writeSelectedRows(0, -1, 0, LABEL_SIZE, writer.getDirectContent());
            writer.setPageEmpty(false);
            document.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Impossible de générer l'étiquette de l'article", e);
        }
    }

    @Override
    public byte[] renderSheet(List<StockItemLabelView> views, OrganizationLogo logo) {
        try {
            Document document = new Document(com.lowagie.text.PageSize.A4, SHEET_MARGIN, SHEET_MARGIN, SHEET_MARGIN, SHEET_MARGIN);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            PdfPTable grid = new PdfPTable(SHEET_COLUMNS);
            grid.setWidthPercentage(100);
            grid.getDefaultCell().setBorder(Rectangle.NO_BORDER);
            grid.setSpacingAfter(SHEET_GAP);
            for (StockItemLabelView view : views) {
                PdfPCell wrapper = new PdfPCell(labelCell(view, logo, 0));
                wrapper.setBorder(Rectangle.NO_BORDER);
                wrapper.setPadding(SHEET_GAP / 2f);
                grid.addCell(wrapper);
            }
            int remainder = views.size() % SHEET_COLUMNS;
            if (remainder != 0) {
                for (int i = remainder; i < SHEET_COLUMNS; i++) {
                    PdfPCell empty = new PdfPCell();
                    empty.setBorder(Rectangle.NO_BORDER);
                    grid.addCell(empty);
                }
            }
            document.add(grid);
            document.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Impossible de générer la planche d'étiquettes", e);
        }
    }

    private PdfPCell labelCell(StockItemLabelView view, OrganizationLogo logo, float fixedSize) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.BOX);
        cell.setBorderColor(BORDER);
        cell.setBorderWidth(0.75f);
        cell.setPadding(8f);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        if (fixedSize > 0) {
            cell.setFixedHeight(fixedSize);
        }

        if (logo.isPresent()) {
            try {
                Image logoImage = Image.getInstance(logo.content());
                logoImage.scaleToFit(10f * MM, 10f * MM);
                logoImage.setAlignment(Element.ALIGN_CENTER);
                cell.addElement(logoImage);
            } catch (Exception e) {
                cell.addElement(serviceNameHeader(view));
            }
        } else {
            cell.addElement(serviceNameHeader(view));
        }

        Image qr = qrCodeGenerator.generatePdfImage(view.qrContent(), 220);
        float qrSize = fixedSize > 0 ? fixedSize * 0.55f : 110f;
        qr.scaleToFit(qrSize, qrSize);
        qr.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(qr);

        Paragraph name = new Paragraph(view.name(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f, Color.BLACK));
        name.setAlignment(Element.ALIGN_CENTER);
        name.setSpacingBefore(5f);
        cell.addElement(name);

        String sub = view.category() != null ? view.category() : "";
        if (view.unit() != null && !view.unit().isBlank()) {
            sub = sub.isBlank() ? view.unit() : sub + " · " + view.unit();
        }
        if (!sub.isBlank()) {
            Paragraph subParagraph = new Paragraph(sub, FontFactory.getFont(FontFactory.HELVETICA, 7.5f, MUTED));
            subParagraph.setAlignment(Element.ALIGN_CENTER);
            cell.addElement(subParagraph);
        }

        return cell;
    }

    private Paragraph serviceNameHeader(StockItemLabelView view) {
        String serviceName = view.serviceName() != null && !view.serviceName().isBlank()
                ? view.serviceName() : DEFAULT_SERVICE_NAME;
        Paragraph header = new Paragraph(serviceName, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7f, NAVY));
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(4f);
        return header;
    }
}
