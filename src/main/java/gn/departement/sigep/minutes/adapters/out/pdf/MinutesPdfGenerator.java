package gn.departement.sigep.minutes.adapters.out.pdf;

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
import gn.departement.sigep.minutes.application.port.out.MinutesPdfRenderer;
import gn.departement.sigep.minutes.application.port.out.MinutesPdfView;
import gn.departement.sigep.minutes.domain.MeetingMinutes;
import gn.departement.sigep.minutes.domain.MinutesPoint;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * Procès-verbal de réunion (PV), format A4, reproduisant le design fourni par le client
 * ("Modèle PV réunion SNIESM/PV Reunion SNIESM.dc.html") — en-tête ministère/service résolu
 * dynamiquement depuis le tenant courant (jamais de nom d'organisation en dur), objet/date/
 * horaire/lieu repris de la réunion associée ({@link MinutesPdfView#objet()} etc.).
 */
@Component
public class MinutesPdfGenerator implements MinutesPdfRenderer {

    private static final float MM = 2.83465f;

    private static final Color BLUE = new Color(0x1f, 0x3a, 0x5f);
    private static final Color GRAY_MUTED = new Color(0x6b, 0x72, 0x80);
    private static final Color GRAY_TEXT = new Color(0x14, 0x1a, 0x22);
    private static final Color GRAY_BORDER = new Color(0xd6, 0xd2, 0xc6);
    private static final Color HIGHLIGHT_BG = new Color(0xf3, 0xf1, 0xea);
    private static final Color FOOTER_GRAY = new Color(0x8a, 0x86, 0x77);

    @Override
    public byte[] render(MinutesPdfView view) {
        try {
            Document document = new Document(PageSize.A4, 18f * MM, 18f * MM, 18f * MM, 20f * MM);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            MeetingMinutes m = view.minutes();

            document.add(header(view));
            document.add(title());
            document.add(subtitle(view.objet()));
            document.add(infoGrid(view));
            document.add(nameSection("PRÉSENTS", m.presents()));
            if (m.absents() != null && !m.absents().isEmpty()) {
                document.add(nameSection("ABSENTS / EXCUSÉS", m.absents()));
            }
            document.add(openingParagraph(view));
            document.add(agendaList(m.points()));
            for (MinutesPoint point : m.points()) {
                document.add(pointSection(m.points().indexOf(point) + 1, point));
            }
            if (m.divers() != null && !m.divers().isBlank()) {
                document.add(sectionHeading("Divers", false));
                document.add(bodyParagraph(m.divers(), 14f));
            }
            document.add(closingParagraph(m));
            document.add(signatureBlock(m));
            document.add(footer(view));

            document.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Impossible de générer le PDF du procès-verbal", e);
        }
    }

    private PdfPTable header(MinutesPdfView view) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 2f});
        table.setSpacingAfter(16f);

        PdfPTable identity = new PdfPTable(2);
        identity.setWidths(new float[]{1f, 4f});
        Image logo = decodeImage(view.logoContent());
        if (logo != null) {
            logo.scaleToFit(42f, 42f);
            PdfPCell logoCell = borderless(new PdfPCell(logo, false));
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            identity.addCell(logoCell);
        } else {
            identity.addCell(borderless(new PdfPCell()));
        }
        PdfPCell nameCell = borderless(new PdfPCell());
        nameCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph service = new Paragraph(upper(view.serviceName()),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, BLUE));
        service.getFont().setStyle(Font.BOLD);
        Paragraph ministry = new Paragraph(view.ministryName() != null ? view.ministryName() : "",
                FontFactory.getFont(FontFactory.HELVETICA, 8f, GRAY_MUTED));
        nameCell.addElement(service);
        nameCell.addElement(ministry);
        identity.addCell(nameCell);

        PdfPCell left = borderBottom(new PdfPCell(identity));
        table.addCell(left);

        PdfPCell right = borderBottom(new PdfPCell());
        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
        right.setVerticalAlignment(Element.ALIGN_BOTTOM);
        Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 9f, GRAY_MUTED);
        Font metaBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f, GRAY_TEXT);
        Paragraph numero = new Paragraph();
        numero.setAlignment(Element.ALIGN_RIGHT);
        numero.add(new Chunk("PV n° ", metaFont));
        numero.add(new Chunk(nullToEmpty(view.minutes().numero()), metaBold));
        Paragraph date = new Paragraph(dateLong(view.date()), metaFont);
        date.setAlignment(Element.ALIGN_RIGHT);
        right.addElement(numero);
        right.addElement(date);
        table.addCell(right);

        return table;
    }

    private Paragraph title() {
        Paragraph p = new Paragraph("Procès-verbal de réunion".toUpperCase(),
                FontFactory.getFont(FontFactory.TIMES_BOLD, 17f, GRAY_TEXT));
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(10f);
        p.setSpacingAfter(4f);
        return withLetterSpacing(p, 0.05f);
    }

    private Paragraph subtitle(String objet) {
        Font font = FontFactory.getFont(FontFactory.TIMES_ITALIC, 12f, new Color(0x37, 0x41, 0x51));
        Paragraph p = new Paragraph(nullToEmpty(objet), font);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(16f);
        return p;
    }

    private PdfPTable infoGrid(MinutesPdfView view) {
        MeetingMinutes m = view.minutes();
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.1f, 2.6f, 1.1f, 2.6f});
        table.setSpacingAfter(16f);
        table.getDefaultCell().setBorder(Rectangle.BOX);
        table.getDefaultCell().setBorderColor(GRAY_BORDER);

        infoCell(table, "Date", dateLong(view.date()));
        infoCell(table, "Horaire", timeRange(view.debut(), m.fin()));
        infoCell(table, "Lieu", nullToEmpty(view.lieu()));
        infoCell(table, "Présidence", nullToEmpty(m.president()));
        infoCell(table, "Secrétariat", nullToEmpty(m.secretaire()));
        infoCell(table, "Participants", (m.presents() != null ? m.presents().size() : 0) + " présent(s)");
        return table;
    }

    private void infoCell(PdfPTable table, String label, String value) {
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA, 9f, GRAY_MUTED);
        Font valueFont = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10f, GRAY_TEXT);
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorderColor(GRAY_BORDER);
        labelCell.setPadding(6f);
        table.addCell(labelCell);
        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value : "", valueFont));
        valueCell.setBorderColor(GRAY_BORDER);
        valueCell.setPadding(6f);
        table.addCell(valueCell);
    }

    private Paragraph nameSection(String heading, List<String> names) {
        Paragraph p = sectionHeading(heading, true);
        Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10.5f, GRAY_TEXT);
        p.add(new Chunk(" " + String.join("  ·  ", names), font));
        return p;
    }

    private Paragraph sectionHeading(String text, boolean inline) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, BLUE);
        Paragraph p = new Paragraph();
        p.setSpacingBefore(inline ? 2f : 10f);
        p.setSpacingAfter(inline ? 6f : 4f);
        Chunk c = new Chunk(text.toUpperCase(), font);
        c.setCharacterSpacing(0.05f * 10.5f);
        p.add(c);
        return p;
    }

    private Paragraph openingParagraph(MinutesPdfView view) {
        String text = "La séance est ouverte à " + nullToEmpty(fmtTime(view.debut()))
                + " sous la présidence de " + nullToEmpty(view.minutes().president()) + ". L'ordre du jour est le suivant :";
        return bodyParagraph(text, 10f);
    }

    private PdfPTable agendaList(List<MinutesPoint> points) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{0.4f, 10f});
        table.setSpacingAfter(16f);
        Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10.5f, GRAY_TEXT);
        for (int i = 0; i < points.size(); i++) {
            PdfPCell num = borderless(new PdfPCell(new Phrase((i + 1) + ".", font)));
            table.addCell(num);
            PdfPCell txt = borderless(new PdfPCell(new Phrase(points.get(i).titre(), font)));
            table.addCell(txt);
        }
        return table;
    }

    private PdfPTable pointSection(int num, MinutesPoint point) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(12f);
        table.setKeepTogether(true);

        Font headingFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 11.5f, GRAY_TEXT);
        PdfPCell heading = borderless(new PdfPCell(new Phrase(num + ". " + nullToEmpty(point.titre()), headingFont)));
        heading.setPaddingBottom(3f);
        table.addCell(heading);

        if (point.discussion() != null && !point.discussion().isBlank()) {
            Font bodyFont = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10.5f, GRAY_TEXT);
            Paragraph body = new Paragraph(point.discussion(), bodyFont);
            body.setLeading(14f);
            PdfPCell bodyCell = borderless(new PdfPCell(body));
            bodyCell.setPaddingBottom(4f);
            table.addCell(bodyCell);
        }

        if (point.decision() != null && !point.decision().isBlank()) {
            Phrase decision = new Phrase();
            decision.add(new Chunk("Décision : ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, BLUE)));
            decision.add(new Chunk(point.decision(), FontFactory.getFont(FontFactory.HELVETICA, 9.5f, GRAY_TEXT)));
            PdfPCell decisionCell = new PdfPCell(new Paragraph(decision));
            decisionCell.setBorder(Rectangle.NO_BORDER);
            decisionCell.setBackgroundColor(HIGHLIGHT_BG);
            decisionCell.setPadding(7f);
            table.addCell(decisionCell);
        }
        return table;
    }

    private Paragraph closingParagraph(MeetingMinutes m) {
        String text = m.fin() != null
                ? "L'ordre du jour étant épuisé, la séance est levée à " + fmtTime(m.fin()) + "."
                : "L'ordre du jour étant épuisé, la séance est levée.";
        Paragraph p = bodyParagraph(text, 6f);
        p.setSpacingAfter(20f);
        return p;
    }

    private PdfPTable signatureBlock(MeetingMinutes m) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 1f});
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);
        table.setKeepTogether(true);

        table.addCell(signatureCell("Le Secrétaire de séance", m.secretaire(), m.signatureSecretaire()));
        table.addCell(signatureCell("Le Président de séance", m.president(), m.signaturePresident()));
        return table;
    }

    private PdfPCell signatureCell(String role, String name, String signatureDataUrl) throws DocumentException {
        PdfPTable inner = new PdfPTable(1);
        inner.setWidthPercentage(100);

        Font roleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, GRAY_TEXT);
        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, GRAY_TEXT);
        PdfPCell roleCell = borderless(new PdfPCell(new Phrase(role, roleFont)));
        inner.addCell(roleCell);
        PdfPCell nameCell = borderless(new PdfPCell(new Phrase(nullToEmpty(name), nameFont)));
        nameCell.setPaddingBottom(4f);
        inner.addCell(nameCell);

        Image signature = decodeSignature(signatureDataUrl);
        PdfPCell sigCell = new PdfPCell();
        sigCell.setBorder(Rectangle.BOTTOM);
        sigCell.setBorderColor(new Color(0x9a, 0x96, 0x86));
        sigCell.setFixedHeight(56f);
        sigCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        if (signature != null) {
            signature.scaleToFit(140f, 50f);
            sigCell.addElement(signature);
        }
        inner.addCell(sigCell);

        PdfPCell wrapper = new PdfPCell(inner);
        wrapper.setBorder(Rectangle.NO_BORDER);
        wrapper.setPadding(6f);
        return wrapper;
    }

    private Paragraph footer(MinutesPdfView view) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 8f, FOOTER_GRAY);
        String text = "Fait à " + nullToEmpty(view.lieu()) + ", le " + dateLong(view.date())
                + " · PV n° " + nullToEmpty(view.minutes().numero());
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(6f);
        return p;
    }

    private Paragraph bodyParagraph(String text, float spacingBefore) {
        Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10.5f, GRAY_TEXT);
        Paragraph p = new Paragraph(text != null ? text : "", font);
        p.setLeading(15f);
        p.setSpacingBefore(spacingBefore);
        p.setSpacingAfter(8f);
        return p;
    }

    private Paragraph withLetterSpacing(Paragraph p, float em) {
        for (Object o : p.getChunks()) {
            if (o instanceof Chunk chunk) {
                chunk.setCharacterSpacing(em * chunk.getFont().getSize());
            }
        }
        return p;
    }

    private PdfPCell borderless(PdfPCell cell) {
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    private PdfPCell borderBottom(PdfPCell cell) {
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderWidth(1.4f);
        cell.setBorderColor(BLUE);
        cell.setPaddingBottom(10f);
        return cell;
    }

    private String dateLong(LocalDate date) {
        if (date == null) {
            return "";
        }
        String dayOfWeek = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        return dayOfWeek + " " + date.getDayOfMonth() + " " + month + " " + date.getYear();
    }

    private String timeRange(LocalTime debut, LocalTime fin) {
        String debutStr = fmtTime(debut);
        String finStr = fmtTime(fin);
        if (finStr == null) {
            return debutStr;
        }
        return debutStr + " – " + finStr;
    }

    private String fmtTime(LocalTime time) {
        return time != null ? time.format(DateTimeFormatter.ofPattern("HH:mm")) : null;
    }

    private String upper(String value) {
        return value != null ? value.toUpperCase() : "";
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }

    private Image decodeImage(byte[] content) {
        if (content == null || content.length == 0) {
            return null;
        }
        try {
            return Image.getInstance(content);
        } catch (Exception e) {
            return null;
        }
    }

    private Image decodeSignature(String dataUrl) {
        if (dataUrl == null || dataUrl.isBlank()) {
            return null;
        }
        try {
            String base64 = dataUrl.contains(",") ? dataUrl.substring(dataUrl.indexOf(',') + 1) : dataUrl;
            byte[] bytes = Base64.getDecoder().decode(base64);
            return Image.getInstance(bytes);
        } catch (Exception e) {
            return null;
        }
    }
}
