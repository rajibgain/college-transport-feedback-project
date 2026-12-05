package edu.college.transport.servlet;

import edu.college.transport.ReportPdfExporter;
import edu.college.transport.TransportDao;
import edu.college.transport.model.Observation;
import edu.college.transport.model.RouteReport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@WebServlet({"/reports", "/reports/pdf"})
public class ReportServlet extends HttpServlet {
    private static final ZoneId TIU_ZONE = ZoneId.of("Asia/Kolkata");
    private final TransportDao dao = new TransportDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String fromText = req.getParameter("from");
            LocalDate from = (fromText == null || fromText.isBlank())
                    ? LocalDate.now(TIU_ZONE).with(DayOfWeek.MONDAY) : LocalDate.parse(fromText);
            String throughText = req.getParameter("through");
            LocalDate through = (throughText == null || throughText.isBlank()) ? from.plusDays(6) : LocalDate.parse(throughText);
            if (through.isBefore(from) || through.isAfter(from.plusDays(6))) {
                throw new IllegalArgumentException("Select an end date from the start date through six days later.");
            }
            List<RouteReport> reportRows = dao.weeklyReport(from, through);
            if (isPdfRequest(req)) {
                List<Observation> observations = dao.listObservationsBetween(from, through);
                sendPdf(resp, from, through, reportRows, observations);
                return;
            }
            req.setAttribute("from", from);
            req.setAttribute("through", through);
            req.setAttribute("reportRows", reportRows);
            req.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(req, resp);
        } catch (DateTimeException e) {
            showValidationError(req, resp, "Enter valid dates in YYYY-MM-DD format.");
        } catch (IllegalArgumentException e) {
            showValidationError(req, resp, e.getMessage() == null ? "Enter valid report dates." : e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("Unable to load weekly report", e);
            req.setAttribute("error", "Could not load the report. Check the database settings and schema.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    private static boolean isPdfRequest(HttpServletRequest req) {
        return "/reports/pdf".equals(req.getServletPath()) || "pdf".equalsIgnoreCase(req.getParameter("format"));
    }

    private void sendPdf(HttpServletResponse resp, LocalDate from, LocalDate through,
                         List<RouteReport> reportRows, List<Observation> observations) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ReportPdfExporter.writeWeeklyReport(buffer, from, through, reportRows, observations, TIU_ZONE, loadLogoBytes());
        byte[] pdfBytes = buffer.toByteArray();
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"tiu-transport-report-" + from + "-to-" + through + ".pdf\"");
        resp.setContentLength(pdfBytes.length);
        resp.getOutputStream().write(pdfBytes);
    }

    private byte[] loadLogoBytes() {
        try (InputStream in = getServletContext().getResourceAsStream("/assets/tiu-logo.png")) {
            return in == null ? null : in.readAllBytes();
        } catch (IOException e) {
            getServletContext().log("Unable to read logo for PDF export", e);
            return null;
        }
    }

    private void showValidationError(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        LocalDate monday = LocalDate.now(TIU_ZONE).with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        req.setAttribute("error", message);
        req.setAttribute("from", monday);
        req.setAttribute("through", sunday);
        try { req.setAttribute("reportRows", dao.weeklyReport(monday, sunday)); }
        catch (SQLException nested) { getServletContext().log("Unable to reload weekly report", nested); }
        req.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(req, resp);
    }
}
