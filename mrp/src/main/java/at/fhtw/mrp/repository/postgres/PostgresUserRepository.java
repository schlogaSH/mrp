package at.fhtw.mrp.repository.postgres;

import at.fhtw.mrp.database.Database;
import at.fhtw.mrp.exception.DatabaseException;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Alles was mit der users Tabelle zu tun hat
public class PostgresUserRepository implements UserRepository {

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Speichern vom User", e);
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
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Suchen vom User", e);
        }
    }

    @Override
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return readUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Suchen vom User", e);
        }
    }

    @Override
    public void updateEmail(int userId, String email) {
        String sql = "UPDATE users SET email = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Fehler beim Ändern der E-Mail", e);
        }
    }

    // macht aus einer Zeile der Tabelle ein User Objekt
    private User readUser(ResultSet rs) throws SQLException {
        User user = new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password")
        );
        user.setEmail(rs.getString("email"));
        return user;
    }
}
