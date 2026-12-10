package gn.departement.sigep.businesscards.adapters.out.pdf;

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
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import gn.departement.sigep.businesscards.application.port.out.BusinessCardRenderer;
import gn.departement.sigep.businesscards.application.port.out.BusinessCardView;
import gn.departement.sigep.common.pdf.QrCodeGenerator;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carte de visite officielle SNIESM, recto/verso, reproduisant au plus près le design fourni par le
 * client (projet-document-sniesm/"Carte de visite *.dc.html") — format exact 85×55mm paysage. Les
 * polices web du design (IBM Plex Sans, Archivo) ne sont pas embarquées (pas de fichier .ttf fourni) :
 * approximées avec Helvetica/Helvetica-Bold, mêmes tailles/graisses/couleurs/espacements.
 */
@Component
public class BusinessCardPdfGenerator implements BusinessCardRenderer {

    private static final float MM = 2.83465f;
    // Dimensions exactes mesurées dans DIMENSION BADGE.pdf (page 2, gabarit fourni par le client) —
    // 85,407 x 55,125mm, pas 85 x 55mm.
    private static final float CARD_WIDTH = 85.407f * MM;
    private static final float CARD_HEIGHT = 55.125f * MM;
    private static final int SHEET_COLUMNS = 2;
    private static final float SHEET_MARGIN_X = 15f * MM;
    private static final float SHEET_MARGIN_Y = 3f * MM;
    private static final float SHEET_GAP = 10f * MM;

    private static final Color BLUE = new Color(0x12, 0x34, 0x5A);
    private static final Color BLUE_SECONDARY = new Color(0x1E, 0x5A, 0xA8);
    private static final Color GREEN = new Color(0x16, 0x83, 0x4A);
    private static final Color RED = new Color(0xCE, 0x11, 0x26);
    private static final Color GOLD = new Color(0xC7, 0x91, 0x00);
    private static final Color GRAY_TEXT = new Color(0x26, 0x34, 0x45);
    private static final Color GRAY_MUTED = new Color(0x5A, 0x68, 0x79);
    private static final Color GRAY_BORDER = new Color(0xC9, 0xD3, 0xDF);

    private final Map<String, Image> imageCache = new HashMap<>();
    private final QrCodeGenerator qrCodeGenerator;

    public BusinessCardPdfGenerator(QrCodeGenerator qrCodeGenerator) {
        this.qrCodeGenerator = qrCodeGenerator;
    }

    @Override
    public byte[] renderSingle(BusinessCardView card) {
        try {
            Document document = new Document(new Rectangle(CARD_WIDTH, CARD_HEIGHT), 0, 0, 0, 0);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();
            PdfContentByte canvas = writer.getDirectContent();

            drawRecto(canvas, 0f, CARD_HEIGHT, card);
            writer.setPageEmpty(false);
            document.newPage();
            drawVerso(canvas, 0f, CARD_HEIGHT, card);
            writer.setPageEmpty(false);

            document.close();
            return out.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("Impossible de générer le PDF de la carte de visite", e);
        }
    }

    @Override
    public byte[] renderSheet(List<BusinessCardView> cards) {
        try {
            Document document = new Document(PageSize.A4, SHEET_MARGIN_X, SHEET_MARGIN_X, SHEET_MARGIN_Y, SHEET_MARGIN_Y);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();
            PdfContentByte canvas = writer.getDirectContent();

            float pageHeight = PageSize.A4.getHeight();
            int rowsPerPage = Math.max(1, (int) Math.floor((pageHeight - 2 * SHEET_MARGIN_Y + SHEET_GAP) / (CARD_HEIGHT + SHEET_GAP)));
            int perPage = SHEET_COLUMNS * rowsPerPage;

            // Rectos
            for (int i = 0; i < cards.size(); i++) {
                int positionOnPage = i % perPage;
                if (i > 0 && positionOnPage == 0) {
                    document.newPage();
                }
                float[] origin = cardOrigin(positionOnPage, pageHeight, rowsPerPage);
                drawRecto(canvas, origin[0], origin[1], cards.get(i));
                writer.setPageEmpty(false);
            }

            // Versos (§demande du DG, même patron que le verso du badge) : une page par page de
            // recto, même grille — planche papier découpée à la main, pas une imprimante duplex.
            for (int i = 0; i < cards.size(); i++) {
                int positionOnPage = i % perPage;
                if (positionOnPage == 0) {
                    document.newPage();
                }
                float[] origin = cardOrigin(positionOnPage, pageHeight, rowsPerPage);
                drawVerso(canvas, origin[0], origin[1], cards.get(i));
                writer.setPageEmpty(false);
            }

            document.close();
            return out.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("Impossible de générer la planche de cartes de visite", e);
        }
    }

    private float[] cardOrigin(int positionOnPage, float pageHeight, int rowsPerPage) {
        int col = positionOnPage % SHEET_COLUMNS;
        int row = positionOnPage / SHEET_COLUMNS;
        float x = SHEET_MARGIN_X + col * (CARD_WIDTH + SHEET_GAP);
        float yTop = pageHeight - SHEET_MARGIN_Y - row * (CARD_HEIGHT + SHEET_GAP);
        return new float[]{x, yTop};
    }

    // ───────────────────────── Recto ─────────────────────────

    private void drawRecto(PdfContentByte canvas, float cardX, float cardTopY, BusinessCardView card) throws IOException {
        float paddingTop = 5f * MM;
        float paddingSide = 5.5f * MM;
        float footerHeight = 3.2f * MM;
        float contentWidth = CARD_WIDTH - 2 * paddingSide;
        float availableHeight = CARD_HEIGHT - paddingTop - footerHeight;

        boolean showQrCode = card.showQrCode();
        PdfPTable grid = new PdfPTable(showQrCode ? 2 : 1);
        grid.setTotalWidth(contentWidth);
        grid.setLockedWidth(true);
        if (showQrCode) {
            grid.setWidths(new float[]{21f, contentWidth / MM - 21f});

            PdfPCell logoCell = new PdfPCell();
            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setVerticalAlignment(Element.ALIGN_TOP);
            // Marge avant la ligne de séparation — sans ça le QR touche le filet, trop collé.
            logoCell.setPaddingRight(2f * MM);

            Image qrImage = qrCodeGenerator.generatePdfImage(buildVCard(card), 300);
            qrImage.scaleAbsolute(19f * MM, 19f * MM);
            qrImage.setAlignment(Image.ALIGN_CENTER);
            logoCell.addElement(qrImage);

            Font contactFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 4.2f, GRAY_MUTED);
            Chunk contactChunk = new Chunk("CONTACT", contactFont);
            contactChunk.setCharacterSpacing(0.14f * 4.2f);
            Paragraph contactLabel = new Paragraph(contactChunk);
            contactLabel.setAlignment(Element.ALIGN_CENTER);
            contactLabel.setSpacingBefore(0.8f * MM);
            logoCell.addElement(contactLabel);

            grid.addCell(logoCell);
        }

        Font ministryFont = FontFactory.getFont(FontFactory.HELVETICA, 5.4f, GRAY_TEXT);

        PdfPCell textCell = new PdfPCell();
        textCell.setBorder(showQrCode ? Rectangle.LEFT : Rectangle.NO_BORDER);
        textCell.setBorderColor(GRAY_BORDER);
        textCell.setBorderWidthLeft(0.6f);
        textCell.setPaddingLeft(showQrCode ? 3.5f * MM : 0f);
        textCell.setVerticalAlignment(Element.ALIGN_TOP);

        Paragraph ministry = new Paragraph(
                "Ministère de l'Éducation Nationale, de l'Alphabétisation, de l'Enseignement Technique et de la Formation Professionnelle",
                ministryFont);
        ministry.setAlignment(Element.ALIGN_CENTER);
        ministry.setLeading(5.4f * 1.35f);
        ministry.setSpacingAfter(2f * MM);
        textCell.addElement(ministry);

        Image sigle = resolveLogo(card, 45f);
        sigle.setAlignment(Image.ALIGN_CENTER);
        textCell.addElement(sigle);
        grid.addCell(textCell);

        float gridHeight = grid.getTotalHeight();
        float topSpacer = Math.max(0f, (availableHeight - gridHeight) / 2f);

        canvas.saveState();
        grid.writeSelectedRows(0, -1, cardX + paddingSide, cardTopY - paddingTop - topSpacer, canvas);
        canvas.restoreState();

        drawBottomBar(canvas, cardX, cardTopY - CARD_HEIGHT, footerHeight);
    }

    // ───────────────────────── Verso ─────────────────────────

    private void drawVerso(PdfContentByte canvas, float cardX, float cardTopY, BusinessCardView card) throws IOException {
        // Filigrane du logo ministère, centré (left:50%,top:54%,transform:translate(-50%,-50%)) —
        // dessiné en premier pour rester SOUS le texte, 36mm, opacité 14% (plus visible qu'avant).
        // Masquable par employé (demande du DG, qui n'en veut pas sur sa carte).
        if (card.showWatermark()) {
            float watermarkWidth = 34f;
            float watermarkHeight = watermarkWidth * imageRatio("logo-mena-etfp.png");
            placeImage(canvas, "logo-mena-etfp.png", cardX, cardTopY,
                    42.5f - watermarkWidth / 2f, 36f - watermarkHeight / 2f, watermarkWidth, 0.26f);
        }

        placeImage(canvas, "armoiries-guinee.png", cardX, cardTopY, 3.4f, 3f, 10.5f, null);
        placeImage(canvas, "embleme-guinee.png", cardX, cardTopY,
                85f - 3.4f - 11.5f, 3.6f, 11.5f, null);

        float paddingSide = 4f * MM;
        // padding:0 12mm sur le bloc central (cumulé au padding:4mm de la carte dans le design,
        // mais {@code left/right:12mm} y est déjà exprimé depuis le bord de la carte) — largeur
        // dispo pour le texte centré :
        float centerWidth = CARD_WIDTH - 2 * (12f * MM);

        PdfPTable center = new PdfPTable(1);
        center.setTotalWidth(centerWidth);
        center.setLockedWidth(true);

        // Nom en Helvetica (non condensée) plus large qu'Archivo condensé (85%, le design d'origine) —
        // réduit la taille pour les noms longs afin de rester sur une ligne et ne jamais déborder sur
        // le pied de carte, plutôt que d'essayer de reproduire un corps de police condensé absent.
        String fullNameUpper = card.fullName() != null ? card.fullName().toUpperCase() : "";
        float nameSize = fullNameUpper.length() > 18 ? 9.5f : 12f;
        addCentered(center, "REPUBLIQUE DE GUINEE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.6f, GRAY_TEXT), 0.04f, 0f, 0.5f * MM);
        addTricolorLine(center);
        addDivider(center, 1.1f);
        addCentered(center, upper(card.ministryName(), DEFAULT_MINISTRY), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 5f, BLUE), 0f, 1.2f * 5f, 0f);
        addDivider(center, 1.1f);
        addCentered(center, serviceWithAcronym(card.serviceName()), FontFactory.getFont(FontFactory.HELVETICA, 5.4f, GRAY_TEXT), 0f, 1.2f * 5.4f, 0f);
        addDivider(center, 0.9f);
        addCentered(center, fullNameUpper, FontFactory.getFont(FontFactory.HELVETICA_BOLD, nameSize, GRAY_TEXT), 0.01f, 1.05f * nameSize, 0.5f * MM);
        if (card.positionTitle() != null && !card.positionTitle().isBlank()) {
            addCentered(center, card.positionTitle().toUpperCase(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 6f, GRAY_TEXT), 0.06f, 1.2f * 6f, 0f);
        }
        if (card.profession() != null && !card.profession().isBlank()) {
            addCentered(center, card.profession().toUpperCase(), FontFactory.getFont(FontFactory.HELVETICA, 5.2f, GRAY_MUTED), 0.18f, 5.2f, 0.3f * MM);
        }

        PdfPTable contact = new PdfPTable(1);
        contact.setTotalWidth(CARD_WIDTH - 2 * paddingSide - 20f * MM);
        contact.setLockedWidth(true);
        addContactLine(contact, "TEL:", formatGuineaPhone(card.phone()));
        if (card.phone2() != null && !card.phone2().isBlank()) {
            addContactLine(contact, "TEL:", formatGuineaPhone(card.phone2()));
        }
        if (card.email() != null && !card.email().isBlank()) {
            addContactLine(contact, "E-MAIL:", card.email());
        }

        float footerHeight = 2.4f * MM;
        float topAreaHeight = CARD_HEIGHT - footerHeight;
        float centerHeight = center.getTotalHeight();
        float contactHeight = contact.getTotalHeight() + 1f * MM;
        float topSpacer = Math.max(0f, (topAreaHeight - centerHeight - contactHeight) / 2f);

        canvas.saveState();
        center.writeSelectedRows(0, -1, cardX + (CARD_WIDTH - centerWidth) / 2f, cardTopY - topSpacer, canvas);
        contact.writeSelectedRows(0, -1, cardX + paddingSide, cardTopY - topSpacer - centerHeight - 1f * MM, canvas);
        canvas.restoreState();

        // Ancré par le bas (pas par une hauteur supposée) : le logo Simandou n'est plus un carré
        // depuis la mise à jour des assets, un calcul figé sur l'ancienne hauteur le faisait
        // remonter jusque sous le nom de l'employé et en masquait la dernière lettre.
        float simandouWidth = 14f;
        float simandouHeight = simandouWidth * imageRatio("simandou-2040.png");
        float simandouBottomMargin = 4f;
        placeImage(canvas, "simandou-2040.png", cardX, cardTopY,
                85f - 3.6f - simandouWidth, 55f - simandouBottomMargin - simandouHeight, simandouWidth, null);

        drawBottomBar(canvas, cardX, cardTopY - CARD_HEIGHT, footerHeight);
    }

    /** vCard 3.0 encodée dans le QR du recto — même structure que le modèle fourni par le client. */
    private String buildVCard(BusinessCardView card) {
        String fullName = card.fullName() != null ? card.fullName().trim() : "";
        String[] parts = fullName.isEmpty() ? new String[0] : fullName.split("\\s+");
        String family = parts.length > 0 ? parts[parts.length - 1] : "";
        String given = parts.length > 1 ? String.join(" ", Arrays.copyOf(parts, parts.length - 1)) : "";

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCARD\r\n").append("VERSION:3.0\r\n");
        sb.append("N:").append(family).append(";").append(given).append(";;;\r\n");
        sb.append("FN:").append(fullName).append("\r\n");
        if (card.serviceName() != null && !card.serviceName().isBlank()) {
            sb.append("ORG:").append(card.serviceName()).append("\r\n");
        }
        if (card.positionTitle() != null && !card.positionTitle().isBlank()) {
            sb.append("TITLE:").append(card.positionTitle()).append("\r\n");
        }
        if (card.phone() != null && !card.phone().isBlank()) {
            sb.append("TEL;TYPE=CELL:").append(card.phone().replaceAll("\\s", "")).append("\r\n");
        }
        if (card.phone2() != null && !card.phone2().isBlank()) {
            sb.append("TEL;TYPE=WORK:").append(card.phone2().replaceAll("\\s", "")).append("\r\n");
        }
        if (card.email() != null && !card.email().isBlank()) {
            sb.append("EMAIL:").append(card.email()).append("\r\n");
        }
        sb.append("END:VCARD");
        return sb.toString();
    }

    private static final String DEFAULT_MINISTRY =
            "Ministère de l'Éducation Nationale, de l'Alphabétisation, de l'Enseignement Technique et de la Formation Professionnelle";

    private String upper(String value, String fallback) {
        String v = (value != null && !value.isBlank()) ? value : fallback;
        return v.toUpperCase();
    }

    private String serviceWithAcronym(String serviceName) {
        return (serviceName != null && !serviceName.isBlank())
                ? serviceName : "Service National des Infrastructures, Equipements Scolaires et Maintenance";
    }

    private void addCentered(PdfPTable table, String text, Font font, float letterSpacingEm, float leading, float spacingAfter) {
        Chunk chunk = new Chunk(text, font);
        if (letterSpacingEm > 0f) {
            chunk.setCharacterSpacing(letterSpacingEm * font.getSize());
        }
        Paragraph p = new Paragraph(chunk);
        p.setAlignment(Element.ALIGN_CENTER);
        if (leading > 0f) {
            p.setLeading(leading);
        }
        if (spacingAfter > 0f) {
            p.setSpacingAfter(spacingAfter);
        }
        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addTricolorLine(PdfPTable table) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 4.6f, GRAY_MUTED);
        Phrase line = new Phrase();
        line.add(new Chunk("TRAVAIL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 4.6f, RED)));
        line.add(new Chunk("  -  ", font));
        line.add(new Chunk("JUSTICE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 4.6f, GOLD)));
        line.add(new Chunk("  -  ", font));
        line.add(new Chunk("SOLIDARITE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 4.6f, GREEN)));
        Paragraph p = new Paragraph(line);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(0.6f * MM);
        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addDivider(PdfPTable table, float marginMm) {
        PdfPTable line = new PdfPTable(1);
        line.setWidthPercentage(100);
        PdfPCell bar = new PdfPCell();
        bar.setBorder(Rectangle.NO_BORDER);
        bar.setBackgroundColor(BLUE);
        bar.setFixedHeight(0.35f * MM);
        line.addCell(bar);
        PdfPCell wrapper = new PdfPCell();
        wrapper.setBorder(Rectangle.NO_BORDER);
        wrapper.setPaddingTop(marginMm * MM);
        wrapper.setPaddingBottom(marginMm * MM);
        wrapper.setFixedHeight(0.35f * MM + 2 * marginMm * MM);
        // Trait court (20mm) centré, pas la pleine largeur de la colonne.
        PdfPTable centeredBar = new PdfPTable(1);
        centeredBar.setTotalWidth(20f * MM);
        centeredBar.setLockedWidth(true);
        PdfPCell shortBar = new PdfPCell();
        shortBar.setBorder(Rectangle.NO_BORDER);
        shortBar.setBackgroundColor(BLUE);
        shortBar.setFixedHeight(0.35f * MM);
        centeredBar.addCell(shortBar);
        PdfPCell outer = new PdfPCell(centeredBar);
        outer.setBorder(Rectangle.NO_BORDER);
        outer.setHorizontalAlignment(Element.ALIGN_CENTER);
        outer.setPaddingTop(marginMm * MM);
        outer.setPaddingBottom(marginMm * MM);
        table.addCell(outer);
    }

    private void addContactLine(PdfPTable table, String label, String value) {
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 4.8f, BLUE_SECONDARY);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 6f, GRAY_TEXT);
        Chunk labelChunk = new Chunk(label + "  ", labelFont);
        labelChunk.setCharacterSpacing(0.12f * 4.8f);
        Phrase line = new Phrase();
        line.add(labelChunk);
        line.add(new Chunk(value != null ? value : "", valueFont));
        Paragraph p = new Paragraph(line);
        p.setLeading(6f * 1.2f);
        p.setSpacingAfter(0.5f * MM);
        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private void drawBottomBar(PdfContentByte canvas, float cardX, float cardBottomY, float height) {
        PdfPTable bar = new PdfPTable(2);
        bar.setTotalWidth(CARD_WIDTH);
        bar.setLockedWidth(true);
        bar.setWidths(new float[]{CARD_WIDTH / MM - 14f, 14f});
        PdfPCell blueCell = new PdfPCell();
        blueCell.setBorder(Rectangle.NO_BORDER);
        blueCell.setBackgroundColor(BLUE);
        blueCell.setFixedHeight(height);
        bar.addCell(blueCell);
        PdfPCell greenCell = new PdfPCell();
        greenCell.setBorder(Rectangle.NO_BORDER);
        greenCell.setBackgroundColor(GREEN);
        greenCell.setFixedHeight(height);
        bar.addCell(greenCell);
        bar.writeSelectedRows(0, -1, cardX, cardBottomY + height, canvas);
    }

    // ───────────────────────── Images ─────────────────────────

    /** Logo affiché sur le recto — le logo personnalisé de l'employé s'il en a téléversé un
     * (demande du client : certains employés veulent leur propre logo), sinon le sigle SNIESM par
     * défaut. */
    private Image resolveLogo(BusinessCardView card, float widthMm) throws IOException {
        if (card.customLogo() != null && card.customLogo().length > 0) {
            Image source = Image.getInstance(card.customLogo());
            float heightMm = widthMm * (source.getHeight() / source.getWidth());
            source.scaleAbsolute(widthMm * MM, heightMm * MM);
            return source;
        }
        return image("sniesm-sigle.png", widthMm);
    }

    private Image image(String resourceName, float widthMm) throws IOException {
        Image source = loadImage(resourceName);
        Image copy = Image.getInstance(source);
        float heightMm = widthMm * (source.getHeight() / source.getWidth());
        copy.scaleAbsolute(widthMm * MM, heightMm * MM);
        return copy;
    }

    private float imageRatio(String resourceName) throws IOException {
        Image source = loadImage(resourceName);
        return source.getHeight() / source.getWidth();
    }

    private void placeImage(
            PdfContentByte canvas, String resourceName, float cardX, float cardTopY,
            float leftMm, float topMm, float widthMm, Float alpha) throws IOException {
        Image img = image(resourceName, widthMm);
        float heightMm = widthMm * imageRatio(resourceName);
        float x = cardX + leftMm * MM;
        float y = cardTopY - topMm * MM - heightMm * MM;
        img.setAbsolutePosition(x, y);
        if (alpha != null) {
            PdfGState gs = new PdfGState();
            gs.setFillOpacity(alpha);
            canvas.saveState();
            canvas.setGState(gs);
            canvas.addImage(img);
            canvas.restoreState();
        } else {
            canvas.addImage(img);
        }
    }

    private Image loadImage(String resourceName) throws IOException {
        Image cached = imageCache.get(resourceName);
        if (cached != null) {
            return cached;
        }
        try (InputStream in = getClass().getResourceAsStream("/businesscards/" + resourceName)) {
            if (in == null) {
                throw new IOException("Ressource image introuvable : " + resourceName);
            }
            Image image = Image.getInstance(in.readAllBytes());
            imageCache.put(resourceName, image);
            return image;
        }
    }

    private String formatGuineaPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return "";
        }

        // Supprimer les espaces et caractères non numériques
        String number = phone.replaceAll("\\D", "");

        // Supprimer l'indicatif 224 s'il est déjà présent
        if (number.startsWith("224") && number.length() == 12) {
            number = number.substring(3);
        }

        // Vérifier que le numéro contient 9 chiffres
        if (number.length() != 9) {
            return phone;
        }

        // Format guinéen : +224 XXX XX XX XX
        return "+224 " + number.substring(0, 3)
                + " " + number.substring(3, 5)
                + " " + number.substring(5, 7)
                + " " + number.substring(7, 9);
    }
}
