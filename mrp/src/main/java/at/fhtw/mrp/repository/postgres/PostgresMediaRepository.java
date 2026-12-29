package at.fhtw.mrp.repository.postgres;

import at.fhtw.mrp.database.Database;
import at.fhtw.mrp.exception.DatabaseException;
import at.fhtw.mrp.repository.MediaRepository;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.MediaType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Alles was mit der media Tabelle zu tun hat
public class PostgresMediaRepository implements MediaRepository {

    // Der Durchschnitt wird bei jedem Laden aus den Ratings berechnet und nicht extra gespeichert.
    // So stimmt er immer, auch wenn ein Rating geändert oder gelöscht wird.
    // COALESCE gibt 0 zurück, wenn es noch keine Ratings gibt. Die Favoriten werden genauso gezählt.
    private static final String SELECT_MEDIA =
            "SELECT m.*, COALESCE((SELECT ROUND(AVG(r.stars), 1) FROM ratings r WHERE r.media_id = m.id), 0) AS average_score, "
            + "(SELECT COUNT(*) FROM favorites f WHERE f.media_id = m.id) AS favorite_count "
            + "FROM media m ";

    @Override
    public List<MediaEntry> findAll() {
        List<MediaEntry> list = new ArrayList<>();
        String sql = SELECT_MEDIA + "ORDER BY m.id";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(readMedia(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Laden der Medien", e);
        }
        return list;
    }

    @Override
    public MediaEntry findById(int id) {
        String sql = SELECT_MEDIA + "WHERE m.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return readMedia(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Laden vom Medium", e);
        }
    }

    // speichert einen neuen Eintrag und gibt die neue id zurück
    @Override
    public int save(MediaEntry media) {
        String sql = "INSERT INTO media (title, description, media_type, release_year, genres, age_restriction, creator_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, media.getTitle());
            stmt.setString(2, media.getDescription());
            stmt.setString(3, media.getMediaType().getValue());
            stmt.setInt(4, media.getReleaseYear());
            stmt.setString(5, String.join(",", media.getGenres()));
            stmt.setInt(6, media.getAgeRestriction());
            stmt.setInt(7, media.getCreatorId());
            ResultSet rs = stmt.executeQuery();
            rs.next();
            return rs.getInt("id");
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Speichern vom Medium", e);
        }
    }

    @Override
    public void update(MediaEntry media) {
        String sql = "UPDATE media SET title = ?, description = ?, media_type = ?, release_year = ?, "
                + "genres = ?, age_restriction = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, media.getTitle());
            stmt.setString(2, media.getDescription());
            stmt.setString(3, media.getMediaType().getValue());
            stmt.setInt(4, media.getReleaseYear());
            stmt.setString(5, String.join(",", media.getGenres()));
            stmt.setInt(6, media.getAgeRestriction());
            stmt.setInt(7, media.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Ändern vom Medium", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM media WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Löschen vom Medium", e);
        }
    }

    private MediaEntry readMedia(ResultSet rs) throws SQLException {
        MediaEntry media = new MediaEntry();
        media.setId(rs.getInt("id"));
        media.setTitle(rs.getString("title"));
        media.setDescription(rs.getString("description"));
        media.setMediaType(MediaType.fromString(rs.getString("media_type")));
        media.setReleaseYear(rs.getInt("release_year"));
        media.setAgeRestriction(rs.getInt("age_restriction"));
        media.setCreatorId(rs.getInt("creator_id"));
        media.setAverageScore(rs.getDouble("average_score"));
        media.setFavoriteCount(rs.getInt("favorite_count"));

        // Genres sind in der Datenbank einfach mit Beistrich getrennt gespeichert
        String genres = rs.getString("genres");
        if (genres != null && !genres.isEmpty()) {
            for (String g : genres.split(",")) {
                media.getGenres().add(g);
            }
        }
        return media;
    }
}
