package edu.college.transport.servlet;

import edu.college.transport.TransportDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/feedback")
public class FeedbackServlet extends HttpServlet {
    private static final String[] CATEGORIES = {"Delay", "Safety", "Cleanliness", "Crowding", "Driver", "Other"};
    private final TransportDao dao = new TransportDao();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("routes", dao.listRoutes(true));
            req.setAttribute("feedbackRows", dao.recentFeedback());
            req.getRequestDispatcher("/WEB-INF/views/feedback.jsp").forward(req, resp);
        } catch (SQLException e) { databaseError(req, resp, e); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            int routeId = Integer.parseInt(req.getParameter("routeId"));
            int rating = Integer.parseInt(req.getParameter("rating"));
            String category = req.getParameter("category");
            String message = req.getParameter("message") == null ? "" : req.getParameter("message").trim();
            if (routeId < 1 || rating < 1 || rating > 5) throw new IllegalArgumentException("Choose a route and a rating from 1 to 5.");
            if (category == null || java.util.Arrays.stream(CATEGORIES).noneMatch(category::equals)) throw new IllegalArgumentException("Choose a feedback category.");
            if (message.length() < 5 || message.length() > 1000) throw new IllegalArgumentException("Feedback must be between 5 and 1,000 characters.");
            dao.addFeedback(routeId, category, rating, message);
            resp.sendRedirect(req.getContextPath() + "/feedback?saved=1");
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Choose a route and enter a rating from 1 to 5."); doGet(req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage()); doGet(req, resp);
        } catch (SQLException e) { databaseError(req, resp, e); }
    }

    private void databaseError(HttpServletRequest req, HttpServletResponse resp, SQLException e) throws ServletException, IOException {
        getServletContext().log("Unable to load or save feedback", e);
        req.setAttribute("error", "Could not load or save feedback. Check the database settings and schema.");
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
    }
}
