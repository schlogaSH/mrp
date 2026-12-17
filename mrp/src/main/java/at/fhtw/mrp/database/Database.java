package at.fhtw.mrp.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Hier wird die Verbindung zur Datenbank im Docker Container aufgebaut.
// Die Werte kommen aus Umgebungsvariablen. Wenn keine gesetzt sind,
// werden die Standardwerte aus der docker-compose.yml verwendet.
public class Database {

    private static final String URL = getEnv("DB_URL", "jdbc:postgresql://localhost:5432/mrp");
    private static final String USER = getEnv("DB_USER", "mrp");
    private static final String PASSWORD = getEnv("DB_PASSWORD", "mrp");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String getEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}
