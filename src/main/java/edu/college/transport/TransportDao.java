package edu.college.transport;

import edu.college.transport.model.Bus;
import edu.college.transport.model.DashboardStats;
import edu.college.transport.model.Feedback;
import edu.college.transport.model.Observation;
import edu.college.transport.model.Route;
import edu.college.transport.model.RouteReport;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** JDBC data access. Each operation owns and closes its connection and statements. */
public class TransportDao {
    private static final String DELAY_MINUTES = "TIMESTAMPDIFF(MINUTE, "
            + "TIMESTAMP(o.observation_date, o.scheduled_time), "
            + "TIMESTAMP(o.observation_date, o.actual_time))";

    public List<Route> listRoutes(boolean activeOnly) throws SQLException {
        String sql = "SELECT id, code, name, origin, destination, active FROM transport_route"
                + (activeOnly ? " WHERE active = TRUE" : "") + " ORDER BY code";
        List<Route> rows = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Route x = new Route();
                x.setId(r.getInt("id")); x.setCode(r.getString("code")); x.setName(r.getString("name"));
                x.setOrigin(r.getString("origin")); x.setDestination(r.getString("destination"));
                x.setActive(r.getBoolean("active")); rows.add(x);
            }
        }
        return rows;
    }

    public List<Bus> listBuses() throws SQLException {
        String sql = "SELECT b.id, b.registration_number, b.capacity, b.route_id, b.active, r.name AS route_name "
                + "FROM bus b JOIN transport_route r ON r.id=b.route_id ORDER BY b.registration_number";
        return readBuses(sql);
    }

    public List<Bus> listObservationBuses() throws SQLException {
        String sql = "SELECT b.id, b.registration_number, b.capacity, b.route_id, b.active, r.name AS route_name "
                + "FROM bus b JOIN transport_route r ON r.id=b.route_id "
                + "WHERE b.active=TRUE AND r.active=TRUE ORDER BY b.registration_number";
        return readBuses(sql);
    }

    private List<Bus> readBuses(String sql) throws SQLException {
        List<Bus> rows = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Bus x = new Bus(); x.setId(r.getInt("id")); x.setRegistrationNumber(r.getString("registration_number"));
                x.setCapacity(r.getInt("capacity")); x.setRouteId(r.getInt("route_id"));
                x.setRouteName(r.getString("route_name")); x.setActive(r.getBoolean("active")); rows.add(x);
            }
        }
        return rows;
    }

    public void saveRoute(Route route) throws SQLException {
        if (route.getId() < 0) throw new IllegalArgumentException("Invalid route record ID.");
        String sql = route.getId() == 0
                ? "INSERT INTO transport_route (code,name,origin,destination,active) VALUES (?,?,?,?,TRUE)"
                : "UPDATE transport_route SET code=?,name=?,origin=?,destination=? WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (route.getId() > 0) requireExisting(c, "transport_route", route.getId(), "Route");
            p.setString(1, route.getCode()); p.setString(2, route.getName());
            p.setString(3, route.getOrigin()); p.setString(4, route.getDestination());
            if (route.getId() != 0) p.setInt(5, route.getId());
            p.executeUpdate();
        }
    }

    public void saveBus(Bus bus) throws SQLException {
        if (bus.getId() < 0) throw new IllegalArgumentException("Invalid bus record ID.");
        if (bus.getCapacity() < 1 || bus.getCapacity() > 100) throw new IllegalArgumentException("Bus capacity must be from 1 to 100.");
        if (bus.getRouteId() < 1) throw new IllegalArgumentException("Choose an active route for this bus.");
        String sql = bus.getId() == 0
                ? "INSERT INTO bus (registration_number,capacity,route_id,active) VALUES (?,?,?,TRUE)"
                : "UPDATE bus SET registration_number=?,capacity=?,route_id=? WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            try (PreparedStatement route = c.prepareStatement("SELECT active FROM transport_route WHERE id=?")) {
                route.setInt(1, bus.getRouteId());
                try (ResultSet r = route.executeQuery()) {
                    if (!r.next() || !r.getBoolean(1)) throw new IllegalArgumentException("Choose an active route for this bus.");
                }
            }
            if (bus.getId() > 0) requireExisting(c, "bus", bus.getId(), "Bus");
            p.setString(1, bus.getRegistrationNumber()); p.setInt(2, bus.getCapacity()); p.setInt(3, bus.getRouteId());
            if (bus.getId() != 0) p.setInt(4, bus.getId());
            p.executeUpdate();
        }
    }

    public void toggleRoute(int id) throws SQLException {
        if (id < 1) throw new IllegalArgumentException("Choose a valid route record.");
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement("UPDATE transport_route SET active=NOT active WHERE id=?")) {
            p.setInt(1, id);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("That route no longer exists. Reload and try again.");
        }
    }

    public void toggleBus(int id) throws SQLException {
        if (id < 1) throw new IllegalArgumentException("Choose a valid bus record.");
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement("UPDATE bus SET active=NOT active WHERE id=?")) {
            p.setInt(1, id);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("That bus no longer exists. Reload and try again.");
        }
    }

    public void addObservation(int busId, int routeId, LocalDate date, String stop,
                               LocalTime scheduled, LocalTime actual) throws SQLException {
        if (busId < 1 || routeId < 1) throw new IllegalArgumentException("Choose an active bus and route.");
        String sql = "INSERT INTO arrival_observation (bus_id,route_id,observation_date,stop_name,scheduled_time,actual_time) "
                + "SELECT b.id,r.id,?,?,?,? FROM bus b JOIN transport_route r ON r.id=b.route_id AND r.id=? "
                + "WHERE b.id=? AND b.active=TRUE AND r.active=TRUE";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(date)); p.setString(2, stop);
            p.setTime(3, Time.valueOf(scheduled)); p.setTime(4, Time.valueOf(actual));
            p.setInt(5, routeId); p.setInt(6, busId);
            if (p.executeUpdate() != 1) {
                throw new IllegalArgumentException("The selected bus must be active and assigned to the selected active route.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("An observation for this bus, date, and stop already exists.", e);
            }
            throw e;
        }
    }

    private static final String OBSERVATION_SELECT =
            "SELECT o.observation_date,b.registration_number,r.code,r.name,o.stop_name,o.scheduled_time,o.actual_time,"
                    + DELAY_MINUTES + " AS delay_minutes "
                    + "FROM arrival_observation o JOIN bus b ON b.id=o.bus_id JOIN transport_route r ON r.id=o.route_id ";

    public List<Observation> listRecentObservations() throws SQLException {
        String sql = OBSERVATION_SELECT + "ORDER BY o.observation_date DESC,o.scheduled_time DESC LIMIT 50";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            return readObservations(p);
        }
    }

    /** Lists all arrival observations within the inclusive date window for reporting exports. */
    public List<Observation> listObservationsBetween(LocalDate from, LocalDate through) throws SQLException {
        String sql = OBSERVATION_SELECT
                + "WHERE o.observation_date BETWEEN ? AND ? "
                + "ORDER BY o.observation_date ASC,r.code ASC,o.scheduled_time ASC";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(from));
            p.setDate(2, Date.valueOf(through));
            return readObservations(p);
        }
    }

    private List<Observation> readObservations(PreparedStatement p) throws SQLException {
        List<Observation> rows = new ArrayList<>();
        try (ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Observation x = new Observation();
                x.setObservationDate(r.getDate("observation_date").toLocalDate());
                x.setBusNumber(r.getString("registration_number"));
                x.setRouteCode(r.getString("code"));
                x.setRouteName(r.getString("name"));
                x.setStopName(r.getString("stop_name"));
                x.setScheduledTime(r.getTime("scheduled_time").toLocalTime());
                x.setActualTime(r.getTime("actual_time").toLocalTime());
                x.setDelayMinutes(r.getLong("delay_minutes"));
                rows.add(x);
            }
        }
        return rows;
    }

    public DashboardStats dashboardStats() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM transport_route WHERE active=TRUE) AS routes,"
                + "(SELECT COUNT(*) FROM bus WHERE active=TRUE) AS buses,"
                + "COUNT(o.id) AS observations,"
                + "COALESCE(SUM(CASE WHEN " + DELAY_MINUTES + " > 0 THEN 1 ELSE 0 END),0) AS late_count,"
                + "COALESCE(AVG(GREATEST(" + DELAY_MINUTES + ",0)),0) AS average_delay,"
                + "(SELECT COUNT(*) FROM route_feedback) AS feedback_count FROM arrival_observation o";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            r.next(); DashboardStats x = new DashboardStats(); x.setRouteCount(r.getInt("routes"));
            x.setBusCount(r.getInt("buses")); x.setObservationCount(r.getInt("observations"));
            x.setLateCount(r.getInt("late_count")); x.setAverageDelayMinutes(r.getDouble("average_delay"));
            x.setFeedbackCount(r.getInt("feedback_count")); return x;
        }
    }

    public List<RouteReport> weeklyReport(LocalDate from, LocalDate through) throws SQLException {
        String sql = "SELECT r.code,r.name,COUNT(o.id) AS observation_count,"
                + "SUM(CASE WHEN " + DELAY_MINUTES + " > 0 THEN 1 ELSE 0 END) AS delayed_count,"
                + "AVG(GREATEST(" + DELAY_MINUTES + ",0)) AS average_delay,"
                + "SUM(CASE WHEN " + DELAY_MINUTES + " <= 0 THEN 1 ELSE 0 END) AS on_time_count "
                + "FROM arrival_observation o JOIN transport_route r ON r.id=o.route_id "
                + "WHERE o.observation_date BETWEEN ? AND ? GROUP BY r.id,r.code,r.name ORDER BY average_delay DESC,r.code";
        List<RouteReport> rows = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(from)); p.setDate(2, Date.valueOf(through));
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    RouteReport x = new RouteReport(); int count = r.getInt("observation_count"); int delayed = r.getInt("delayed_count");
                    x.setRouteCode(r.getString("code")); x.setRouteName(r.getString("name"));
                    x.setObservationCount(count); x.setDelayedCount(delayed); x.setAverageDelayMinutes(r.getDouble("average_delay"));
                    x.setOnTimeRate(count == 0 ? 0 : (r.getDouble("on_time_count") * 100.0 / count));
                    x.setFrequentlyDelayed(count >= 3 && delayed * 2 >= count); rows.add(x);
                }
            }
        }
        return rows;
    }

    public void addFeedback(int routeId, String category, int rating, String message) throws SQLException {
        if (routeId < 1) throw new IllegalArgumentException("Choose an active route.");
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be from 1 to 5.");
        if (category == null || !List.of("Delay", "Safety", "Cleanliness", "Crowding", "Driver", "Other").contains(category)) {
            throw new IllegalArgumentException("Choose a valid feedback category.");
        }
        if (message == null || message.trim().length() < 5 || message.trim().length() > 1000) {
            throw new IllegalArgumentException("Feedback must be between 5 and 1,000 characters.");
        }
        String sql = "INSERT INTO route_feedback (route_id,category,rating,message) "
                + "SELECT id,?,?,? FROM transport_route WHERE id=? AND active=TRUE";
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, category); p.setInt(2, rating); p.setString(3, message.trim()); p.setInt(4, routeId);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("Choose a route that is currently active.");
        }
    }

    private static void requireExisting(Connection c, String table, int id, String label) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM " + table + " WHERE id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException(label + " no longer exists. Reload and try again.");
            }
        }
    }

    public List<Feedback> recentFeedback() throws SQLException {
        String sql = "SELECT r.code,r.name,f.category,f.rating,f.message,f.submitted_at FROM route_feedback f "
                + "JOIN transport_route r ON r.id=f.route_id ORDER BY f.submitted_at DESC LIMIT 10";
        List<Feedback> rows = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Feedback x = new Feedback(); x.setRouteCode(r.getString("code")); x.setRouteName(r.getString("name"));
                x.setCategory(r.getString("category")); x.setRating(r.getInt("rating")); x.setMessage(r.getString("message"));
                Timestamp ts = r.getTimestamp("submitted_at");
                x.setSubmittedAt(ts == null ? LocalDateTime.now(ZoneId.of("Asia/Kolkata")) : ts.toLocalDateTime()); rows.add(x);
            }
        }
        return rows;
    }
}
