package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.SessionRepository;
import at.fhtw.mrp.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDateTime;
import java.util.UUID;

// Logik für Registrierung, Login und Token prüfen
public class UserService {

    // so lange ist ein Token nach dem Login gültig
    private static final int TOKEN_VALID_HOURS = 24;

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    public UserService(UserRepository userRepository, SessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    public void register(String username, String password) {
        if (isEmpty(username) || isEmpty(password)) {
            throw new ApiException(400, "Username und Passwort duerfen nicht leer sein");
        }
        if (userRepository.findByUsername(username) != null) {
            throw new ApiException(409, "Username ist schon vergeben");
        }
        // Das Passwort wird nie im Klartext gespeichert, nur der Hash.
        // gensalt() erzeugt einen zufälligen Salt, dadurch haben gleiche Passwörter verschiedene Hashes.
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        userRepository.save(new User(0, username, hash));
    }

    // gibt den neuen Token zurück
    public String login(String username, String password) {
        if (isEmpty(username) || isEmpty(password)) {
            throw new ApiException(400, "Username und Passwort duerfen nicht leer sein");
        }
        User user = userRepository.findByUsername(username);
        // checkpw hasht das eingegebene Passwort mit dem Salt aus dem gespeicherten Hash und vergleicht
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new ApiException(401, "Username oder Passwort falsch");
        }
        // zufälliger Token, jeder Login bekommt eine eigene Session
        String token = UUID.randomUUID().toString();
        sessionRepository.save(token, user.getId(), LocalDateTime.now().plusHours(TOKEN_VALID_HOURS));
        return token;
    }

    // gibt den eingeloggten User zurück, sonst 401
    public User authenticate(String token) {
        if (isEmpty(token)) {
            throw new ApiException(401, "Kein Token mitgeschickt");
        }
        User user = sessionRepository.findUserByToken(token);
        if (user == null) {
            throw new ApiException(401, "Token ist ungueltig oder abgelaufen");
        }
        return user;
    }

    // beendet nur diese eine Session, andere Logins vom selben User bleiben gültig
    public void logout(String token) {
        authenticate(token);
        sessionRepository.delete(token);
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
