package at.fhtw.mrp.repository.postgres;

import at.fhtw.mrp.database.Database;
import at.fhtw.mrp.repository.UserRepository;
import at.fhtw.mrp.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Alles was mit der users Tabelle zu tun hat
public class PostgresUserRepository implements UserRepository {

    // speichert einen neuen User, gibt false zurück wenn es nicht geklappt hat
    @Override
    public boolean save(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Fehler beim Speichern vom User: " + e.getMessage());
            return false;
        }
    }

    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return readUser(rs);
            }
        } catch (SQLException e) {
            System.out.println("Fehler beim Suchen vom User: " + e.getMessage());
        }
        return null;
    }

    @Override
    public User findByToken(String token) {
        String sql = "SELECT * FROM users WHERE token = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return readUser(rs);
            }
        } catch (SQLException e) {
            System.out.println("Fehler beim Suchen vom Token: " + e.getMessage());
        }
        return null;
    }

    @Override
    public void updateToken(int userId, String token) {
        String sql = "UPDATE users SET token = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Fehler beim Speichern vom Token: " + e.getMessage());
        }
    }

    // macht aus einer Zeile der Tabelle ein User Objekt
    private User readUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("token")
        );
    }
}
