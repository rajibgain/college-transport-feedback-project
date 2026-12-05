package edu.college.transport;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a short-lived MySQL connection using environment-based configuration. */
public final class Db {
    private Db() { }

    public static Connection getConnection() throws SQLException {
        String url = setting("DB_URL", "jdbc:mysql://localhost:3306/college_transport?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata");
        String user = requiredSetting("DB_USER");
        String password = requiredSetting("DB_PASSWORD");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver is not available.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String requiredSetting(String key) throws SQLException {
        String value = System.getenv(key);
        if (value == null) {
            throw new SQLException("Required database setting " + key + " is missing.");
        }
        return value;
    }
}
