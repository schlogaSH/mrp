package at.fhtw.mrp.service;

import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.UserRepository;

import java.util.UUID;

// Logik für Registrierung, Login und Token prüfen
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // gibt false zurück wenn Daten fehlen oder der Name schon vergeben ist
    public boolean register(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        if (userRepository.findByUsername(username) != null) {
            return false;
        }
        // TODO: Passwort später noch hashen, jetzt wird es noch im Klartext gespeichert (I know, eigentlich ein No-GO :/)
        return userRepository.save(new User(0, username, password, null));
    }

    // gibt den Token zurück oder null wenn Username/Passwort falsch sind
    public String login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            return null;
        }
        // zufälliger Token
        String token = UUID.randomUUID().toString();
        userRepository.updateToken(user.getId(), token);
        return token;
    }

    // sucht den User zum Token, null heißt nicht eingeloggt
    public User getUserByToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return userRepository.findByToken(token);
    }
}
