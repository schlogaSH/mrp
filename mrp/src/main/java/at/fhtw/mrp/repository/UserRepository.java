package at.fhtw.mrp.repository;

import at.fhtw.mrp.model.User;

// Beschreibt, was man mit Usern in der Datenbank machen kann.
// Die Services kennen nur dieses Interface, nicht die PostgreSQL-Klasse.
// So kann man im Unit-Test später ein Mock-Objekt übergeben.
public interface UserRepository {

    void save(User user);

    // gibt null zurück, wenn es den User nicht gibt
    User findByUsername(String username);

    // gibt null zurück, wenn der Token zu keinem User gehört
    User findByToken(String token);

    void updateToken(int userId, String token);
}
