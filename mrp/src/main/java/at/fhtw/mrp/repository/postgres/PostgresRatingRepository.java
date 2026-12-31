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

    // zählt die Likes gleich mit, damit jedes Rating seine Like-Anzahl kennt
    private static final String SELECT_RATING =
            "SELECT r.*, (SELECT COUNT(*) FROM rating_likes l WHERE l.rating_id = r.id) AS likes FROM ratings r ";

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
        String sql = SELECT_RATING + "WHERE r.id = ?";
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
        String sql = SELECT_RATING + "WHERE r.media_id = ? AND r.user_id = ?";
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
        String sql = SELECT_RATING + "WHERE r.media_id = ? ORDER BY r.created_at";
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
    public List<Rating> findByUser(int userId) {
        List<Rating> list = new ArrayList<>();
        String sql = SELECT_RATING + "WHERE r.user_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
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

    @Override
    public boolean hasLiked(int ratingId, int userId) {
        String sql = "SELECT 1 FROM rating_likes WHERE rating_id = ? AND user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ratingId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Prüfen vom Like", e);
        }
    }

    @Override
    public void addLike(int ratingId, int userId) {
        String sql = "INSERT INTO rating_likes (rating_id, user_id) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ratingId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Speichern vom Like", e);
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
        rating.setLikes(rs.getInt("likes"));
        return rating;
    }
}
