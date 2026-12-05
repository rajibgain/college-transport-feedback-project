package edu.college.transport;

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
import edu.college.transport.model.Observation;
import edu.college.transport.model.RouteReport;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Renders the weekly transport performance report and observation log as a PDF document. */
public final class ReportPdfExporter {
    private static final Color BRAND_RED = new Color(242, 24, 44);
    private static final Color INK = new Color(27, 27, 27);
    private static final Color MUTED = new Color(102, 102, 102);
    private static final Color LINE = new Color(224, 224, 224);
    private static final Color HEADER_BG = new Color(246, 246, 246);
    private static final Color GOOD_GREEN = new Color(38, 114, 78);
    private static final Color WARN_RED = new Color(194, 59, 43);

    private static final Font EYEBROW_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, BRAND_RED);
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, INK);
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, INK);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, MUTED);
    private static final Font TH_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, MUTED);
    private static final Font CELL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9, INK);
    private static final Font CELL_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, INK);
    private static final Font GOOD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, GOOD_GREEN);
    private static final Font WARN_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, WARN_RED);
    private static final Font KPI_VALUE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, INK);
    private static final Font FOOTNOTE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8, MUTED);

    private static final DateTimeFormatter GENERATED_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");

    private ReportPdfExporter() { }

    public static void writeWeeklyReport(
            OutputStream out,
            LocalDate from,
            LocalDate through,
            List<RouteReport> reportRows,
            List<Observation> observations,
            ZoneId zone,
            byte[] logoBytes
    ) throws IOException {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            addHeader(document, from, through, zone, logoBytes);
            addSummaryCards(document, reportRows);
            addRouteSummaryTable(document, from, through, reportRows);
            addObservationTable(document, observations);

            Paragraph footnote = new Paragraph(
                    "Methodology: Frequently delayed means at least 3 observations with 50% or more late arrivals in the selected period. "
                            + "Average delay treats early or on-time arrivals as zero minutes.",
                    FOOTNOTE_FONT
            );
            footnote.setSpacingBefore(12);
            document.add(footnote);
        } catch (DocumentException e) {
            throw new IOException("Unable to generate PDF report.", e);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private static void addHeader(Document document, LocalDate from, LocalDate through, ZoneId zone, byte[] logoBytes)
            throws DocumentException {
        if (logoBytes != null && logoBytes.length > 0) {
            try {
                Image logo = Image.getInstance(logoBytes);
                logo.scaleToFit(160, 42);
                logo.setSpacingAfter(6);
                document.add(logo);
            } catch (Exception ignored) {
                // Continue without logo if the image cannot be decoded.
            }
        }

        Paragraph eyebrow = new Paragraph("TECHNO INDIA UNIVERSITY, KOLKATA · TRANSPORT OPERATIONS", EYEBROW_FONT);
        eyebrow.setSpacingAfter(2);
        document.add(eyebrow);

        Paragraph title = new Paragraph("Weekly Transport Performance Report", TITLE_FONT);
        title.setSpacingAfter(4);
        document.add(title);

        String generatedAt = ZonedDateTime.now(zone).format(GENERATED_FMT);
        Paragraph meta = new Paragraph(
                "Reporting period: " + from + " to " + through + "   |   Generated: " + generatedAt,
                SUBTITLE_FONT
        );
        meta.setSpacingAfter(14);
        document.add(meta);
    }

    private static void addSummaryCards(Document document, List<RouteReport> reportRows) throws DocumentException {
        int totalTrips = 0;
        int totalLate = 0;
        int flaggedRoutes = 0;
        for (RouteReport row : reportRows) {
            totalTrips += row.getObservationCount();
            totalLate += row.getDelayedCount();
            if (row.isFrequentlyDelayed()) {
                flaggedRoutes++;
            }
        }

        PdfPTable grid = new PdfPTable(4);
        grid.setWidthPercentage(100);
        grid.setSpacingAfter(16);
        grid.addCell(kpiCell("Routes with data", String.valueOf(reportRows.size())));
        grid.addCell(kpiCell("Observed trips", String.valueOf(totalTrips)));
        grid.addCell(kpiCell("Late arrivals", String.valueOf(totalLate)));
        grid.addCell(kpiCell("Flagged routes", String.valueOf(flaggedRoutes)));
        document.add(grid);
    }

    private static PdfPCell kpiCell(String label, String value) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(9);
        cell.setBorderColor(LINE);
        cell.setBackgroundColor(HEADER_BG);
        Paragraph labelP = new Paragraph(label, TH_FONT);
        labelP.setSpacingAfter(2);
        Paragraph valueP = new Paragraph(value, KPI_VALUE_FONT);
        cell.addElement(labelP);
        cell.addElement(valueP);
        return cell;
    }

    private static void addRouteSummaryTable(Document document, LocalDate from, LocalDate through, List<RouteReport> reportRows)
            throws DocumentException {
        Paragraph heading = new Paragraph("Route Comparison (" + from + " to " + through + ")", SECTION_FONT);
        heading.setSpacingAfter(6);
        document.add(heading);

        if (reportRows.isEmpty()) {
            Paragraph empty = new Paragraph("No arrival observations were recorded for these dates.", SUBTITLE_FONT);
            empty.setSpacingAfter(14);
            document.add(empty);
            return;
        }

        PdfPTable table = new PdfPTable(new float[]{2.5f, 1.0f, 0.8f, 1.2f, 1.1f, 1.6f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.setSpacingAfter(16);

        for (String h : new String[]{"Route", "Observed", "Late", "Avg delay", "On-time rate", "Status"}) {
            table.addCell(headerCell(h));
        }

        for (RouteReport row : reportRows) {
            table.addCell(bodyCell(row.getRouteCode() + " - " + row.getRouteName(), CELL_BOLD, Element.ALIGN_LEFT));
            table.addCell(bodyCell(String.valueOf(row.getObservationCount()), CELL_FONT, Element.ALIGN_RIGHT));
            table.addCell(bodyCell(String.valueOf(row.getDelayedCount()), CELL_FONT, Element.ALIGN_RIGHT));
            table.addCell(bodyCell(formatOneDecimal(row.getAverageDelayMinutes()) + " min", CELL_FONT, Element.ALIGN_RIGHT));
            table.addCell(bodyCell(formatOneDecimal(row.getOnTimeRate()) + "%", CELL_FONT, Element.ALIGN_RIGHT));
            table.addCell(bodyCell(
                    row.isFrequentlyDelayed() ? "Frequently delayed" : "Within threshold",
                    row.isFrequentlyDelayed() ? WARN_FONT : GOOD_FONT,
                    Element.ALIGN_LEFT
            ));
        }
        document.add(table);
    }

    private static void addObservationTable(Document document, List<Observation> observations) throws DocumentException {
        Paragraph heading = new Paragraph("Scheduled vs. Actual Arrival Log", SECTION_FONT);
        heading.setSpacingAfter(6);
        document.add(heading);

        if (observations.isEmpty()) {
            Paragraph empty = new Paragraph("No arrival log entries fall inside the selected date range.", SUBTITLE_FONT);
            document.add(empty);
            return;
        }

        PdfPTable table = new PdfPTable(new float[]{1.2f, 1.2f, 1.4f, 1.6f, 1.0f, 1.0f, 1.0f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        for (String h : new String[]{"Date", "Route", "Bus", "Stop", "Scheduled", "Actual", "Difference"}) {
            table.addCell(headerCell(h));
        }

        for (Observation item : observations) {
            long delay = item.getDelayMinutes();
            String diffText = delay > 0 ? "+" + delay + " min" : delay + " min";
            Font diffFont = delay > 0 ? WARN_FONT : GOOD_FONT;

            table.addCell(bodyCell(String.valueOf(item.getObservationDate()), CELL_FONT, Element.ALIGN_LEFT));
            table.addCell(bodyCell(item.getRouteCode(), CELL_BOLD, Element.ALIGN_LEFT));
            table.addCell(bodyCell(item.getBusNumber(), CELL_FONT, Element.ALIGN_LEFT));
            table.addCell(bodyCell(item.getStopName(), CELL_FONT, Element.ALIGN_LEFT));
            table.addCell(bodyCell(String.valueOf(item.getScheduledTime()), CELL_FONT, Element.ALIGN_LEFT));
            table.addCell(bodyCell(String.valueOf(item.getActualTime()), CELL_FONT, Element.ALIGN_LEFT));
            table.addCell(bodyCell(diffText, diffFont, Element.ALIGN_RIGHT));
        }
        document.add(table);
    }

    private static PdfPCell headerCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text.toUpperCase(Locale.ROOT), TH_FONT));
        cell.setBackgroundColor(HEADER_BG);
        cell.setBorderColor(LINE);
        cell.setBorderWidthTop(0.75f);
        cell.setBorderWidthBottom(1f);
        cell.setBorderWidthLeft(0);
        cell.setBorderWidthRight(0);
        cell.setPadding(6);
        return cell;
    }

    private static PdfPCell bodyCell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(LINE);
        cell.setBorderWidthBottom(0.5f);
        cell.setPadding(6);
        return cell;
    }

    private static String formatOneDecimal(double value) {
        return String.format(Locale.US, "%.1f", value);
    }
}
