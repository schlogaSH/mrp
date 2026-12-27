package at.fhtw.mrp.repository.postgres;

import at.fhtw.mrp.database.Database;
import at.fhtw.mrp.exception.DatabaseException;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.SessionRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

// Alles was mit der sessions Tabelle zu tun hat
public class PostgresSessionRepository implements SessionRepository {

    @Override
    public void save(String token, int userId, LocalDateTime expiresAt) {
        String sql = "INSERT INTO sessions (token, user_id, expires_at) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            stmt.setInt(2, userId);
            stmt.setTimestamp(3, Timestamp.valueOf(expiresAt));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Speichern der Session", e);
        }
    }

    @Override
    public User findUserByToken(String token) {
        // nur Sessions, die noch nicht abgelaufen sind
        String sql = "SELECT u.* FROM sessions s JOIN users u ON s.user_id = u.id "
                + "WHERE s.token = ? AND s.expires_at > NOW()";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Suchen der Session", e);
        }
    }

    @Override
    public void delete(String token) {
        String sql = "DELETE FROM sessions WHERE token = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Löschen der Session", e);
        }
    }
}
