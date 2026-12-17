package at.fhtw.mrp.repository;

import at.fhtw.mrp.model.User;

// Beschreibt, was man mit Usern in der Datenbank machen kann.
// Die Services kennen nur dieses Interface, nicht die PostgreSQL-Klasse.
// So kann man im Unit-Test später ein Mock-Objekt übergeben.
public interface UserRepository {

    boolean save(User user);

    User findByUsername(String username);

    User findByToken(String token);

    void updateToken(int userId, String token);
}
