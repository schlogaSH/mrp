package at.fhtw.mrp.repository.postgres;

import at.fhtw.mrp.database.Database;
import at.fhtw.mrp.exception.DatabaseException;
import at.fhtw.mrp.repository.FavoriteRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Alles was mit der favorites Tabelle zu tun hat
public class PostgresFavoriteRepository implements FavoriteRepository {

    @Override
    public void add(int userId, int mediaId) {
        String sql = "INSERT INTO favorites (user_id, media_id) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, mediaId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Speichern vom Favoriten", e);
        }
    }

    @Override
    public void remove(int userId, int mediaId) {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND media_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, mediaId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Löschen vom Favoriten", e);
        }
    }

    @Override
    public boolean exists(int userId, int mediaId) {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND media_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, mediaId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Prüfen vom Favoriten", e);
        }
    }

    @Override
    public List<Integer> findMediaIdsByUser(int userId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT media_id FROM favorites WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt("media_id"));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Laden der Favoriten", e);
        }
        return ids;
    }
}
