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
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.Locale;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final ZoneId TIU_ZONE = ZoneId.of("Asia/Kolkata");
    private final TransportDao dao = new TransportDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate today = LocalDate.now(TIU_ZONE);
        LocalDate monday = today.with(WeekFields.of(Locale.UK).dayOfWeek(), 1);
        req.setAttribute("today", today);
        req.setAttribute("weekStart", monday);
        req.setAttribute("weekEnd", monday.plusDays(6));
        try {
            req.setAttribute("stats", dao.dashboardStats());
            req.setAttribute("weeklyRows", dao.weeklyReport(monday, monday.plusDays(6)));
            req.setAttribute("recentFeedback", dao.recentFeedback());
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            getServletContext().log("Unable to load dashboard", e);
            req.setAttribute("error", "Could not load the dashboard. Check the database settings and schema, then reload.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}
