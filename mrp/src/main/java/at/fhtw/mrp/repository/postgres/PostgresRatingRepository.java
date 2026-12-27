package at.fhtw.mrp.repository.postgres;

import at.fhtw.mrp.database.Database;
import at.fhtw.mrp.exception.DatabaseException;
import at.fhtw.mrp.model.Rating;
import at.fhtw.mrp.repository.RatingRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Alles was mit der ratings Tabelle zu tun hat
public class PostgresRatingRepository implements RatingRepository {

    @Override
    public int save(Rating rating) {
        String sql = "INSERT INTO ratings (media_id, user_id, stars, comment) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, rating.getMediaId());
            stmt.setInt(2, rating.getUserId());
            stmt.setInt(3, rating.getStars());
            stmt.setString(4, rating.getComment());
            ResultSet rs = stmt.executeQuery();
            rs.next();
            return rs.getInt("id");
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Speichern vom Rating", e);
        }
    }

    @Override
    public Rating findById(int id) {
        String sql = "SELECT * FROM ratings WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return readRating(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Laden vom Rating", e);
        }
    }

    @Override
    public Rating findByMediaAndUser(int mediaId, int userId) {
        String sql = "SELECT * FROM ratings WHERE media_id = ? AND user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mediaId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return readRating(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Laden vom Rating", e);
        }
    }

    @Override
    public List<Rating> findByMedia(int mediaId) {
        List<Rating> list = new ArrayList<>();
        String sql = "SELECT * FROM ratings WHERE media_id = ? ORDER BY created_at";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mediaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(readRating(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Laden der Ratings", e);
        }
        return list;
    }

    @Override
    public void update(Rating rating) {
        String sql = "UPDATE ratings SET stars = ?, comment = ?, confirmed = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, rating.getStars());
            stmt.setString(2, rating.getComment());
            stmt.setBoolean(3, rating.isConfirmed());
            stmt.setInt(4, rating.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Ändern vom Rating", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM ratings WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Löschen vom Rating", e);
        }
    }

    // macht aus einer Zeile der Tabelle ein Rating Objekt
    private Rating readRating(ResultSet rs) throws SQLException {
        Rating rating = new Rating();
        rating.setId(rs.getInt("id"));
        rating.setMediaId(rs.getInt("media_id"));
        rating.setUserId(rs.getInt("user_id"));
        rating.setStars(rs.getInt("stars"));
        rating.setComment(rs.getString("comment"));
        rating.setConfirmed(rs.getBoolean("confirmed"));
        rating.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return rating;
    }
}
