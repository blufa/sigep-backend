package gn.departement.sigep.delivery.adapters.out.pdf;

import com.lowagie.text.Chunk;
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
import java.io.IOException;
import java.io.InputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bon de livraison, reproduisant le modèle fourni par le client ("Bon de livraison SNIESM.dc.html") :
 * en-tête République de Guinée/ministère/armoiries, grille d'informations, tableau des lignes, bloc de
 * confirmation QR, trois blocs de signature. Le logo et le nom du ministère/service viennent de
 * {@code TenantSettingsUseCases} (configurables par chaque tenant, voir page Paramètres) — seules les
 * armoiries de la République de Guinée, emblème national, restent fixes. Suivi d'une grille
 * d'étiquettes colis (nombre fixé par {@link DeliveryView#packageCount()}, 4 par page A4), à découper
 * et coller sur chaque paquet physique — permet de vérifier à l'arrivée qu'aucun colis n'a disparu en
 * route (toutes les étiquettes renvoient au même QR de confirmation, il n'y a pas de confirmation par
 * colis séparée).
 */
@Component
public class DeliveryPdfGenerator implements DeliveryPdfRenderer {

    private static final Color NAVY = new Color(0x0F, 0x2A, 0x5C);
    private static final Color RED = new Color(0xCE, 0x11, 0x26);
    private static final Color GOLD = new Color(0xFC, 0xD1, 0x16);
    private static final Color GREEN = new Color(0x00, 0x94, 0x60);
    private static final Color INK = new Color(0x14, 0x21, 0x3D);
    private static final Color MUTED = new Color(0x5a, 0x67, 0x82);
    private static final Color BORDER = new Color(0xc3, 0xcb, 0xdc);

    private final QrCodeGenerator qrCodeGenerator;
    private final Map<String, Image> imageCache = new HashMap<>();

    public DeliveryPdfGenerator(QrCodeGenerator qrCodeGenerator) {
        this.qrCodeGenerator = qrCodeGenerator;
    }

    private static final String DEFAULT_MINISTRY_NAME =
            "Ministère de l'Éducation Nationale, de l'Alphabétisation, de l'Enseignement Technique et de la Formation Professionnelle";
    private static final String DEFAULT_SERVICE_NAME =
            "Service National des Infrastructures, Équipements Scolaires et Maintenance";

    @Override
    public byte[] render(DeliveryView view, OrganizationLogo logo) {
        try {
            Document document = new Document(PageSize.A4, 28f, 28f, 24f, 24f);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(ministryHeader(view, logo));
            document.add(rule(1.2f, 10f, 14f));
            document.add(titleRow(view, logo));
            document.add(infoGrid(view));
            document.add(linesTable(view));
            document.add(confirmationBox(view));
            document.add(signatureZone());
            document.add(footer(view));

            int packageCount = Math.max(1, view.packageCount());
            for (int i = 0; i < packageCount; i += 4) {
                document.newPage();
                document.add(packageLabelGrid(view, logo, i, packageCount));
            }

            document.close();
            return out.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("Impossible de générer le PDF du bon de livraison", e);
        }
    }

    // ───────────────────────── Page 1 : bon de livraison ─────────────────────────

    private PdfPTable ministryHeader(DeliveryView view, OrganizationLogo logo) throws IOException {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 3.2f, 1f});

        PdfPCell leftLogo = new PdfPCell(logoImage(logo, "logo-mena-etfp.png", 46f));
        leftLogo.setBorder(Rectangle.NO_BORDER);
        leftLogo.setHorizontalAlignment(Element.ALIGN_LEFT);
        leftLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(leftLogo);

        PdfPCell centerCell = new PdfPCell();
        centerCell.setBorder(Rectangle.NO_BORDER);
        centerCell.setHorizontalAlignment(Element.ALIGN_CENTER);

        centerCell.addElement(centeredLetterSpaced("RÉPUBLIQUE DE GUINÉE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, NAVY), 0.1f, 2f));
        centerCell.addElement(centered("Travail – Justice – Solidarité", FontFactory.getFont(FontFactory.HELVETICA, 9f, MUTED), 3f));
        centerCell.addElement(tricolorBar(46f, 3f, 3f));
        Paragraph ministry = new Paragraph(
                orDefault(view.ministryName(), DEFAULT_MINISTRY_NAME).toUpperCase(Locale.FRENCH),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, NAVY));
        ministry.setAlignment(Element.ALIGN_CENTER);
        ministry.setLeading(11f);
        ministry.setSpacingAfter(2f);
        centerCell.addElement(ministry);
        centerCell.addElement(centered(
                orDefault(view.serviceName(), DEFAULT_SERVICE_NAME),
                FontFactory.getFont(FontFactory.HELVETICA, 8.5f, MUTED), 0f));
        table.addCell(centerCell);

        // Armoiries de la République de Guinée : emblème national, identique pour tous les
        // ministères/services guinéens — pas un élément d'identité visuelle du tenant, contrairement
        // au logo ci-dessus (voir TenantSettingsUseCases#getLogo).
        PdfPCell rightLogo = new PdfPCell(image("armoiries-guinee.png", 46f));
        rightLogo.setBorder(Rectangle.NO_BORDER);
        rightLogo.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(rightLogo);

        return table;
    }

    private PdfPTable rule(float heightPt, float spacingBefore, float spacingAfter) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingBefore(spacingBefore);
        table.setSpacingAfter(spacingAfter);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBackgroundColor(NAVY);
        cell.setFixedHeight(heightPt);
        table.addCell(cell);
        return table;
    }

    private PdfPTable titleRow(DeliveryView view, OrganizationLogo logo) throws IOException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingAfter(14f);

        PdfPCell logoCell = new PdfPCell(logoImage(logo, "sniesm-sigle.png", 48f));
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        table.addCell(logoCell);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        titleCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        Paragraph title = new Paragraph("BON DE LIVRAISON", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 17f, NAVY));
        title.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(title);
        Paragraph number = new Paragraph("N° " + view.numero(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f, RED));
        number.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(number);
        table.addCell(titleCell);

        return table;
    }

    private PdfPTable infoGrid(DeliveryView view) {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingAfter(16f);

        infoCell(table, "ENTREPÔT D'ORIGINE", view.warehouseName());
        infoCell(table, "DATE D'ÉDITION", dateLong());
        infoCell(table, "STATUT", statusLabel(view));
        infoCell(table, "DESTINATION", view.destinationName());
        infoCell(table, "CONTACT DESTINATAIRE", nullToDash(view.destinationContact()));
        infoCell(table, "TÉLÉPHONE", nullToDash(view.destinationPhone()));

        return table;
    }

    private void infoCell(PdfPTable table, String label, String value) {
        PdfPCell cell = new PdfPCell();
        cell.setBorderColor(BORDER);
        cell.setPadding(8f);
        Paragraph p = new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, MUTED));
        p.setSpacingAfter(3f);
        cell.addElement(p);
        cell.addElement(new Paragraph(value != null ? value : "", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, INK)));
        table.addCell(cell);
    }

    private PdfPTable linesTable(DeliveryView view) {
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{0.6f, 2.6f, 1.1f, 1.1f, 1f, 1.6f});
        table.setSpacingAfter(16f);

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE);
        for (String label : new String[]{"N°", "Article", "Unité", "Qté expédiée", "Qté reçue", "Observations"}) {
            PdfPCell cell = new PdfPCell(new Phrase(label, headFont));
            cell.setBackgroundColor(NAVY);
            cell.setBorderColor(NAVY);
            cell.setPadding(7f);
            table.addCell(cell);
        }
        table.setHeaderRows(1);

        Font numFont = FontFactory.getFont(FontFactory.HELVETICA, 9f, MUTED);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, INK);
        Font mutedFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, MUTED);
        int index = 1;
        for (LineView line : view.lines()) {
            addCell(table, String.format("%02d", index++), numFont, Element.ALIGN_LEFT);
            addCell(table, line.itemName(), cellFont, Element.ALIGN_LEFT);
            addCell(table, line.itemUnit() != null ? line.itemUnit() : "—", mutedFont, Element.ALIGN_LEFT);
            addCell(table, String.valueOf(line.quantityShipped()), cellFont, Element.ALIGN_RIGHT);
            addCell(table, line.quantityReceived() != null ? String.valueOf(line.quantityReceived()) : "—", mutedFont, Element.ALIGN_RIGHT);
            addCell(table, "", mutedFont, Element.ALIGN_LEFT);
        }
        return table;
    }

    private void addCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(BORDER);
        cell.setPadding(7f);
        cell.setHorizontalAlignment(align);
        table.addCell(cell);
    }

    private PdfPTable confirmationBox(DeliveryView view) {
        PdfPTable outer = new PdfPTable(2);
        outer.setWidthPercentage(100);
        outer.setWidths(new float[]{1f, 3.2f});
        outer.setSpacingAfter(16f);

        Image qr = qrCodeGenerator.generatePdfImage(view.publicUrl(), 220);
        qr.scaleToFit(70f, 70f);
        PdfPCell qrCell = new PdfPCell(qr, false);
        qrCell.setBorderColor(BORDER);
        qrCell.setPadding(10f);
        qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        outer.addCell(qrCell);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorderColor(BORDER);
        textCell.setPadding(10f);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph title = new Paragraph("CONFIRMATION DE RÉCEPTION", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, NAVY));
        title.setSpacingAfter(4f);
        textCell.addElement(title);
        textCell.addElement(new Paragraph(
                "À faire signer par le directeur de l'établissement destinataire à la réception — en scannant le "
                        + "QR ci-contre avec son téléphone, qui ouvre une page de confirmation en ligne (quantités "
                        + "reçues + signature électronique).",
                FontFactory.getFont(FontFactory.HELVETICA, 9f, INK)));
        outer.addCell(textCell);

        return outer;
    }

    private PdfPTable signatureZone() {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingAfter(16f);

        signatureCell(table, "EXPÉDITEUR (MAGASINIER)", "Nom, date, signature et cachet");
        signatureCell(table, "TRANSPORTEUR", "Nom, date et signature");
        signatureCell(table, "RÉCEPTIONNAIRE (DIRECTEUR)", "Nom, date, signature et cachet");
        return table;
    }

    private void signatureCell(PdfPTable table, String label, String instruction) {
        PdfPCell cell = new PdfPCell();
        cell.setBorderColor(BORDER);
        cell.setPadding(8f);
        cell.setFixedHeight(60f);
        cell.setVerticalAlignment(Element.ALIGN_TOP);
        Paragraph p = new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, MUTED));
        p.setSpacingAfter(4f);
        cell.addElement(p);
        cell.addElement(new Paragraph(instruction, FontFactory.getFont(FontFactory.HELVETICA, 8.5f, MUTED)));
        table.addCell(cell);
    }

    private PdfPTable footer(DeliveryView view) {
        PdfPTable wrapper = new PdfPTable(1);
        wrapper.setWidthPercentage(100);

        PdfPCell barCell = new PdfPCell(tricolorBar(100f, 2.2f, 0f));
        barCell.setBorder(Rectangle.NO_BORDER);
        barCell.setPaddingBottom(4f);
        wrapper.addCell(barCell);

        PdfPTable line = new PdfPTable(2);
        line.setWidthPercentage(100);
        String serviceLabel = orDefault(view.serviceName(), DEFAULT_SERVICE_NAME);
        PdfPCell left = new PdfPCell(new Phrase(serviceLabel + " · Bon de livraison N° " + view.numero(), FontFactory.getFont(FontFactory.HELVETICA, 8.5f, MUTED)));
        left.setBorder(Rectangle.NO_BORDER);
        line.addCell(left);
        PdfPCell right = new PdfPCell(new Phrase("Page 1", FontFactory.getFont(FontFactory.HELVETICA, 8.5f, MUTED)));
        right.setBorder(Rectangle.NO_BORDER);
        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
        line.addCell(right);
        PdfPCell lineCell = new PdfPCell(line);
        lineCell.setBorder(Rectangle.NO_BORDER);
        wrapper.addCell(lineCell);

        return wrapper;
    }

    // ───────────────────────── Pages suivantes : étiquettes colis ─────────────────────────

    /** Grille 2×2 (4 étiquettes par page A4) à partir de l'index {@code startIndex} (0-based) —
     * au-delà de l'ancienne mise en page à 2 par page, trop grande pour un simple autocollant de
     * colis (demande explicite : "3 ou 4 sur une page A4"). */
    private PdfPTable packageLabelGrid(DeliveryView view, OrganizationLogo logo, int startIndex, int total) throws IOException {
        PdfPTable grid = new PdfPTable(2);
        grid.setWidthPercentage(100);
        grid.getDefaultCell().setBorder(Rectangle.NO_BORDER);
        grid.setSpacingAfter(10f);

        int endIndex = Math.min(startIndex + 4, total);
        for (int i = startIndex; i < endIndex; i++) {
            PdfPCell cell = new PdfPCell(packageLabel(view, logo, i + 1, total));
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPadding(5f);
            grid.addCell(cell);
        }
        if ((endIndex - startIndex) % 2 != 0) {
            PdfPCell empty = new PdfPCell();
            empty.setBorder(Rectangle.NO_BORDER);
            grid.addCell(empty);
        }
        return grid;
    }

    private PdfPTable packageLabel(DeliveryView view, OrganizationLogo logo, int index, int total) throws IOException {
        PdfPTable outer = new PdfPTable(1);
        outer.setWidthPercentage(100);

        PdfPCell border = new PdfPCell();
        border.setBorderColor(NAVY);
        border.setBorderWidth(1.2f);
        border.setPadding(0f);

        PdfPTable inner = new PdfPTable(1);
        inner.setWidthPercentage(100);

        PdfPTable headRow = new PdfPTable(2);
        headRow.setWidthPercentage(100);
        PdfPCell headLeft = new PdfPCell();
        headLeft.setBorder(Rectangle.BOTTOM);
        headLeft.setBorderColor(NAVY);
        headLeft.setPadding(6f);
        headLeft.addElement(logoImage(logo, "logo-mena-etfp.png", 20f));
        headRow.addCell(headLeft);
        PdfPCell headRight = new PdfPCell(logoImage(logo, "sniesm-sigle.png", 22f));
        headRight.setBorder(Rectangle.BOTTOM);
        headRight.setBorderColor(NAVY);
        headRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
        headRight.setPadding(6f);
        headRow.addCell(headRight);
        PdfPCell headCell = new PdfPCell(headRow);
        headCell.setBorder(Rectangle.NO_BORDER);
        headCell.setPadding(0f);
        inner.addCell(headCell);

        PdfPTable body = new PdfPTable(2);
        body.setWidthPercentage(100);
        body.setWidths(new float[]{1f, 1.3f});

        Image qr = qrCodeGenerator.generatePdfImage(view.publicUrl(), 220);
        qr.scaleToFit(80f, 80f);
        PdfPCell qrCell = new PdfPCell(qr, false);
        qrCell.setBorder(Rectangle.NO_BORDER);
        qrCell.setPadding(8f);
        qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        body.addCell(qrCell);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(Rectangle.NO_BORDER);
        textCell.setPadding(8f);
        textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        textCell.addElement(labeled("BON DE LIVRAISON", "N° " + view.numero(), 12f, NAVY));
        textCell.addElement(labeled("ARTICLE", articleSummary(view.lines()), 9f, INK));
        textCell.addElement(labeled("DESTINATION", view.destinationName(), 8.5f, INK));
        Paragraph colisLine = new Paragraph();
        colisLine.setSpacingBefore(4f);
        colisLine.add(new Chunk("COLIS  ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7f, MUTED)));
        colisLine.add(new Chunk(index + " / " + total, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f, RED)));
        textCell.addElement(colisLine);

        body.addCell(textCell);
        PdfPCell bodyCell = new PdfPCell(body);
        bodyCell.setBorder(Rectangle.NO_BORDER);
        bodyCell.setPadding(0f);
        bodyCell.setMinimumHeight(140f);
        inner.addCell(bodyCell);

        PdfPCell barCell = new PdfPCell(tricolorBar(100f, 2f, 0f));
        barCell.setBorder(Rectangle.NO_BORDER);
        barCell.setPadding(0f);
        inner.addCell(barCell);

        border.addElement(inner);
        outer.addCell(border);
        return outer;
    }

    private String articleSummary(List<LineView> lines) {
        if (lines.isEmpty()) {
            return "—";
        }
        if (lines.size() == 1) {
            return lines.get(0).itemName();
        }
        return lines.size() + " articles";
    }

    // ───────────────────────── Helpers ─────────────────────────

    private Paragraph labeled(String label, String value, float valueSize, Color valueColor) {
        Paragraph p = new Paragraph();
        p.setSpacingAfter(5f);
        Chunk labelChunk = new Chunk(label + "\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, MUTED));
        labelChunk.setCharacterSpacing(0.6f);
        p.add(labelChunk);
        p.add(new Chunk(value != null ? value : "—", FontFactory.getFont(FontFactory.HELVETICA_BOLD, valueSize, valueColor)));
        return p;
    }

    private Paragraph centered(String text, Font font, float spacingAfter) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        if (spacingAfter > 0f) {
            p.setSpacingAfter(spacingAfter);
        }
        return p;
    }

    private Paragraph centeredLetterSpaced(String text, Font font, float letterSpacingEm, float spacingAfter) {
        Chunk chunk = new Chunk(text, font);
        chunk.setCharacterSpacing(letterSpacingEm * font.getSize());
        Paragraph p = new Paragraph(chunk);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(spacingAfter);
        return p;
    }

    private PdfPTable tricolorBar(float widthPt, float heightPt, float spacingAfter) {
        PdfPTable bar = new PdfPTable(3);
        bar.setWidthPercentage(100);
        if (widthPt > 0) {
            bar.setTotalWidth(widthPt);
            bar.setLockedWidth(false);
        }
        if (spacingAfter > 0f) {
            bar.setSpacingAfter(spacingAfter);
        }
        addBarCell(bar, RED, heightPt);
        addBarCell(bar, GOLD, heightPt);
        addBarCell(bar, GREEN, heightPt);
        return bar;
    }

    private void addBarCell(PdfPTable bar, Color color, float heightPt) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBackgroundColor(color);
        cell.setFixedHeight(heightPt);
        bar.addCell(cell);
    }

    private String statusLabel(DeliveryView view) {
        return switch (view.status()) {
            case EN_TRANSIT -> "En transit";
            case CONFIRMEE -> "Confirmée";
            case ECART_SIGNALE -> "Écart signalé";
        };
    }

    private String dateLong() {
        return java.time.LocalDate.now(ZoneId.of("Africa/Conakry")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH));
    }

    private String nullToDash(String value) {
        return value != null && !value.isBlank() ? value : "—";
    }

    /** Logo du tenant si configuré ({@code TenantSettingsUseCases#getLogo}), sinon l'image SNIESM
     * historique du classpath — mêmes règles que {@code BadgeCardPdfGenerator}. */
    private Image logoImage(OrganizationLogo logo, String fallbackResourceName, float widthPt) throws IOException {
        if (!logo.isPresent()) {
            return image(fallbackResourceName, widthPt);
        }
        try {
            Image source = Image.getInstance(logo.content());
            float heightPt = widthPt * (source.getHeight() / source.getWidth());
            source.scaleAbsolute(widthPt, heightPt);
            return source;
        } catch (Exception e) {
            return image(fallbackResourceName, widthPt);
        }
    }

    private String orDefault(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }

    private Image image(String resourceName, float widthPt) throws IOException {
        Image cached = imageCache.get(resourceName);
        Image source = cached != null ? cached : loadImage(resourceName);
        Image copy = Image.getInstance(source);
        float heightPt = widthPt * (source.getHeight() / source.getWidth());
        copy.scaleAbsolute(widthPt, heightPt);
        return copy;
    }

    private Image loadImage(String resourceName) throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/businesscards/" + resourceName)) {
            if (in == null) {
                throw new IOException("Ressource image introuvable : " + resourceName);
            }
            Image image = Image.getInstance(in.readAllBytes());
            imageCache.put(resourceName, image);
            return image;
        }
    }
}
