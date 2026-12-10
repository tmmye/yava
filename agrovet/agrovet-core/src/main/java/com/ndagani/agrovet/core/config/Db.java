package com.ndagani.agrovet.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Db {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final Properties PROPERTIES = loadProperties();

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
        return DriverManager.getConnection(url, user, password);
    }
}
