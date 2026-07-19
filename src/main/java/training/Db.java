package training;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens a JDBC connection to MySQL.
 * OpenClinic equivalent: MedwanQuery.getInstance().getAdminConnection()
 *
 * Connection settings come from environment variables set in docker-compose.yml.
 */
public final class Db {
    private Db() {
    }

    public static Connection getConnection() throws SQLException {
        String host = env("DB_HOST", "127.0.0.1");
        String port = env("DB_PORT", "13307");
        String name = env("DB_NAME", "training_hospital");
        String user = env("DB_USER", "training");
        String password = env("DB_PASSWORD", "training");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false";

        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found", e);
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }
}
