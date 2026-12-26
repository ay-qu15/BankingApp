package database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String CONFIG_FILE = "database.properties";

    private static final HikariDataSource dataSource;

    static {
        Properties properties = loadProperties();
        validateProperties(properties);

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(properties.getProperty("db.url"));
        config.setUsername(properties.getProperty("db.user"));
        config.setPassword(properties.getProperty("db.password"));

        try {
            dataSource = new HikariDataSource(config);
        } catch (RuntimeException e) {
            System.err.println("Failed to initialize database connection pool: "
                    + e.getMessage());
            throw e;
        }
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream input =
                     DatabaseConnection.class.getClassLoader()
                             .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new RuntimeException(
                        "Database configuration file not found on classpath: "
                                + CONFIG_FILE
                );
            }

            properties.load(input);

            return properties;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load database configuration from "
                            + CONFIG_FILE,
                    e
            );
        }
    }

    private static void validateProperties(Properties properties) {
        validateProperty(properties, "db.url");
        validateProperty(properties, "db.user");
        validateProperty(properties, "db.password");
    }

    private static void validateProperty(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new RuntimeException(
                    "Missing required database configuration property: " + key
            );
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}