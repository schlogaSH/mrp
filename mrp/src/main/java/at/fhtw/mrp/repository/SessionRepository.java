package at.fhtw.mrp.repository;

import at.fhtw.mrp.model.User;

import java.time.LocalDateTime;

// Verwaltet die Login-Sessions. Die Tokens sind getrennt vom User gespeichert,
// dadurch kann ein User mehrere Sessions haben und jede läuft einzeln ab.
public interface SessionRepository {

    void save(String token, int userId, LocalDateTime expiresAt);

    // gibt null zurück, wenn der Token unbekannt oder abgelaufen ist
    User findUserByToken(String token);

    void delete(String token);
}
