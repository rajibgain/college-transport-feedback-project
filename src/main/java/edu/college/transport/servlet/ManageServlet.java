package edu.college.transport.servlet;

import edu.college.transport.TransportDao;
import edu.college.transport.model.Bus;
import edu.college.transport.model.Route;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

@WebServlet("/manage")
public class ManageServlet extends HttpServlet {
    private final TransportDao dao = new TransportDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try { loadPage(req); req.getRequestDispatcher("/WEB-INF/views/manage.jsp").forward(req, resp); }
        catch (SQLException e) { databaseError(req, resp, e); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            if ("route".equals(action)) {
                Route route = new Route(); route.setId(integer(req.getParameter("id"), 0));
                route.setCode(required(req.getParameter("code"), "Route code", 12).toUpperCase(Locale.ROOT));
                if (!route.getCode().matches("[A-Z0-9][A-Z0-9-]{0,11}")) {
                    throw new IllegalArgumentException("Route code may use letters, numbers, and hyphens only.");
                }
                route.setName(required(req.getParameter("name"), "Route name", 80));
                route.setOrigin(required(req.getParameter("origin"), "Origin", 80));
                route.setDestination(required(req.getParameter("destination"), "Destination", 80));
                dao.saveRoute(route);
            } else if ("bus".equals(action)) {
                Bus bus = new Bus(); bus.setId(integer(req.getParameter("id"), 0));
                bus.setRegistrationNumber(required(req.getParameter("registrationNumber"), "Registration number", 20).toUpperCase(Locale.ROOT));
                if (!bus.getRegistrationNumber().matches("[A-Z0-9][A-Z0-9 -]{0,19}")) {
                    throw new IllegalArgumentException("Registration numbers may use letters, numbers, spaces, and hyphens only.");
                }
                bus.setCapacity(Integer.parseInt(req.getParameter("capacity"))); bus.setRouteId(Integer.parseInt(req.getParameter("routeId")));
                if (bus.getCapacity() < 1 || bus.getCapacity() > 100) throw new IllegalArgumentException("Bus capacity must be from 1 to 100.");
                dao.saveBus(bus);
            } else if ("toggleRoute".equals(action)) dao.toggleRoute(Integer.parseInt(req.getParameter("id")));
            else if ("toggleBus".equals(action)) dao.toggleBus(Integer.parseInt(req.getParameter("id")));
            else throw new IllegalArgumentException("Unknown management action.");
            resp.sendRedirect(req.getContextPath() + "/manage?saved=1");
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Enter valid numeric values for capacity, route, and record ID."); doGet(req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage()); doGet(req, resp);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                getServletContext().log("Duplicate route code or bus registration number", e);
                req.setAttribute("error", "That route code or bus registration number is already in use.");
                doGet(req, resp);
            } else databaseError(req, resp, e);
        }
    }

    private static int integer(String value, int fallback) { return value == null || value.isBlank() ? fallback : Integer.parseInt(value); }
    private static String required(String input, String label, int max) {
        String value = input == null ? "" : input.trim();
        if (value.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        if (value.length() > max) throw new IllegalArgumentException(label + " must be at most " + max + " characters.");
        return value;
    }
    private void loadPage(HttpServletRequest req) throws SQLException {
        req.setAttribute("routes", dao.listRoutes(false)); req.setAttribute("activeRoutes", dao.listRoutes(true)); req.setAttribute("buses", dao.listBuses());
    }
    private void databaseError(HttpServletRequest req, HttpServletResponse resp, SQLException e) throws ServletException, IOException {
        getServletContext().log("Unable to load or update bus and route records", e);
        req.setAttribute("error", "Could not load or update bus and route records. Check the database settings and schema.");
        try { loadPage(req); } catch (SQLException nested) { getServletContext().log("Unable to reload management page", nested); }
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
    }
}
