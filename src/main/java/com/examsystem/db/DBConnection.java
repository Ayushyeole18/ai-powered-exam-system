package com.examsystem.db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central point for obtaining JDBC {@link Connection}s to the MySQL
 * database. Reads connection details from {@code db.properties} on the
 * classpath (see resources/db.properties.example) so credentials never
 * need to be hard-coded or committed to source control.
 *
 * DAOs call {@link #getConnection()} and are responsible for closing the
 * connection (or the try-with-resources block) when done -- this class
 * intentionally does not hand out a single shared connection, since Swing
 * event-dispatch code may perform several independent queries.
 */
public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        loadConfig();
    }

    private DBConnection() {
        // utility class
    }

    private static void loadConfig() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception e) {
            System.err.println("Warning: could not read " + CONFIG_FILE + ": " + e.getMessage());
        }

        // Fall back to sensible local defaults / environment variables so the
        // app still boots even without a properties file present.
        url = props.getProperty("db.url",
                System.getenv().getOrDefault("EXAM_DB_URL",
                        "jdbc:mysql://localhost:3306/exam_system?useSSL=false&serverTimezone=UTC"));
        user = props.getProperty("db.user",
                System.getenv().getOrDefault("EXAM_DB_USER", "root"));
        password = props.getProperty("db.password",
                System.getenv().getOrDefault("EXAM_DB_PASSWORD", ""));

        try {
            // Modern drivers auto-register via SPI, but loading explicitly
            // keeps this working on older JDBC driver jars too.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver not found on classpath. " +
                    "Add mysql-connector-j as a dependency (see pom.xml).");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
