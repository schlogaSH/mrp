package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.UserRepository;

import java.util.UUID;

// Logik für Registrierung, Login und Token prüfen
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(String username, String password) {
        if (isEmpty(username) || isEmpty(password)) {
            throw new ApiException(400, "Username und Passwort duerfen nicht leer sein");
        }
        if (userRepository.findByUsername(username) != null) {
            throw new ApiException(409, "Username ist schon vergeben");
        }
        // TODO: Passwort noch hashen, wird im naechsten Schritt eingebaut
        userRepository.save(new User(0, username, password, null));
    }

    // gibt den neuen Token zurück
    public String login(String username, String password) {
        if (isEmpty(username) || isEmpty(password)) {
            throw new ApiException(400, "Username und Passwort duerfen nicht leer sein");
        }
        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            throw new ApiException(401, "Username oder Passwort falsch");
        }
        // zufälliger Token
        String token = UUID.randomUUID().toString();
        userRepository.updateToken(user.getId(), token);
        return token;
    }

    // gibt den eingeloggten User zurück, sonst 401
    public User authenticate(String token) {
        if (isEmpty(token)) {
            throw new ApiException(401, "Kein Token mitgeschickt");
        }
        User user = userRepository.findByToken(token);
        if (user == null) {
            throw new ApiException(401, "Token ist ungueltig");
        }
        return user;
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
