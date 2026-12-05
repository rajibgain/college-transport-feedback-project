package edu.college.transport.servlet;

import edu.college.transport.TransportDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

@WebServlet("/observations")
public class ObservationServlet extends HttpServlet {
    private static final ZoneId TIU_ZONE = ZoneId.of("Asia/Kolkata");
    private final TransportDao dao = new TransportDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("today", LocalDate.now(TIU_ZONE));
        try {
            req.setAttribute("routes", dao.listRoutes(true));
            req.setAttribute("buses", dao.listObservationBuses());
            req.setAttribute("observations", dao.listRecentObservations());
            req.getRequestDispatcher("/WEB-INF/views/observations.jsp").forward(req, resp);
        } catch (SQLException e) { databaseError(req, resp, e); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            int busId = Integer.parseInt(req.getParameter("busId"));
            int routeId = Integer.parseInt(req.getParameter("routeId"));
            LocalDate date = LocalDate.parse(required(req.getParameter("observationDate"), "Observation date", 10));
            LocalTime scheduled = parseMinuteTime(req.getParameter("scheduledTime"), "Scheduled arrival");
            LocalTime actual = parseMinuteTime(req.getParameter("actualTime"), "Actual arrival");
            String stop = required(req.getParameter("stopName"), "Stop name", 80);
            if (busId < 1 || routeId < 1) throw new IllegalArgumentException("Choose a bus and route.");
            LocalDate today = LocalDate.now(TIU_ZONE);
            if (date.isAfter(today)) throw new IllegalArgumentException("Observation date cannot be in the future.");
            if (date.equals(today) && actual.isAfter(LocalTime.now(TIU_ZONE))) {
                throw new IllegalArgumentException("Actual arrival time cannot be in the future.");
            }
            dao.addObservation(busId, routeId, date, stop, scheduled, actual);
            resp.sendRedirect(req.getContextPath() + "/observations?saved=1");
        } catch (NumberFormatException | DateTimeParseException e) {
            req.setAttribute("error", "Enter a valid date, time, bus, and route."); doGet(req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage()); doGet(req, resp);
        } catch (SQLException e) { databaseError(req, resp, e); }
    }

    private static String required(String input, String label, int maxLength) {
        String value = input == null ? "" : input.trim();
        if (value.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        if (value.length() > maxLength) throw new IllegalArgumentException(label + " must be at most " + maxLength + " characters.");
        return value;
    }

    private static LocalTime parseMinuteTime(String input, String label) {
        LocalTime value = LocalTime.parse(required(input, label, 8));
        if (value.getSecond() != 0 || value.getNano() != 0) {
            throw new IllegalArgumentException(label + " must use minute precision (HH:mm).");
        }
        return value;
    }

    private void databaseError(HttpServletRequest req, HttpServletResponse resp, SQLException e) throws ServletException, IOException {
        getServletContext().log("Unable to load or save observations", e);
        req.setAttribute("error", "Could not save or load observations. Check the database settings and schema.");
        try { req.setAttribute("routes", dao.listRoutes(true)); req.setAttribute("buses", dao.listBuses().stream().filter(b -> b.isActive()).toList()); }
        catch (SQLException nested) { getServletContext().log("Unable to reload observation form", nested); }
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
    }
}
