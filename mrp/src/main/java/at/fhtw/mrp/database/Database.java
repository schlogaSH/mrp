package at.fhtw.mrp.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Hier wird die Verbindung zur Datenbank im Docker Container aufgebaut
public class Database {

    private static final String URL = "jdbc:postgresql://localhost:5432/mrp";
    private static final String USER = "mrp";
    private static final String PASSWORD = "mrp";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
