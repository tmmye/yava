package com.ndagani.agrovet.core.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

public final class Db {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final Properties PROPERTIES = loadProperties();
    private static volatile boolean initialized = false;

    private Db() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = Db.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Could not find " + PROPERTIES_FILE + " on the classpath");
            }
            properties.load(input);

            String driver = properties.getProperty("db.driver");
            if (driver != null && !driver.isBlank()) {
                try {
                    Class.forName(driver);
                } catch (ClassNotFoundException e) {
                    throw new IllegalStateException("JDBC driver not found: " + driver, e);
                }
            }
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + PROPERTIES_FILE, e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = PROPERTIES.getProperty("db.url");
        String user = PROPERTIES.getProperty("db.user");
        String password = PROPERTIES.getProperty("db.password");

        Connection connection;
        if (user == null || user.isBlank()) {
            connection = DriverManager.getConnection(url);
        } else {
            connection = DriverManager.getConnection(url, user, password);
        }

        if (url != null && url.startsWith("jdbc:sqlite:")) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
        }

        initializeIfNeeded(url, connection);
        return connection;
    }

    private static synchronized void initializeIfNeeded(String url, Connection connection) throws SQLException {
        if (initialized || url == null || !url.startsWith("jdbc:sqlite:")) {
            return;
        }

        if (hasAnyUser(connection)) {
            initialized = true;
            return;
        }

        runSqlScript(connection, "schema.sql");
        if (!hasAnyUser(connection)) {
            runSqlScript(connection, "seed.sql");
        }
        initialized = true;
    }

    private static boolean hasAnyUser(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            // Ensure table exists check is cheap; if table missing this throws.
            try (ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM users")) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private static void runSqlScript(Connection connection, String resourceName) throws SQLException {
        String sql = loadResource(resourceName);
        if (sql == null || sql.isBlank()) {
            return;
        }

        String[] statements = sql.split(";");
        try (Statement statement = connection.createStatement()) {
            for (String raw : statements) {
                String trimmed = stripComments(raw).trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                statement.execute(trimmed);
            }
        }
    }

    private static String stripComments(String sql) {
        StringBuilder out = new StringBuilder();
        String[] lines = sql.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                continue;
            }
            out.append(line).append('\n');
        }
        return out.toString();
    }

    private static String loadResource(String resourceName) {
        try (InputStream input = Db.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                return null;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load resource: " + resourceName, e);
        }
    }
}
