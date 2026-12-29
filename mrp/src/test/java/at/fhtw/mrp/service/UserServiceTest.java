package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.SessionRepository;
import at.fhtw.mrp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testet die Regeln für Registrierung, Login und Token.
// Die Repositories sind Mocks, es wird also keine echte Datenbank gebraucht.
class UserServiceTest {

    private UserRepository userRepository;
    private SessionRepository sessionRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        sessionRepository = mock(SessionRepository.class);
        userService = new UserService(userRepository, sessionRepository);
    }

    @Test
    void registerWithEmptyPasswordIsRejected() {
        ApiException e = assertThrows(ApiException.class, () -> userService.register("anna", ""));

        assertEquals(400, e.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerWithExistingUsernameIsRejected() {
        when(userRepository.findByUsername("anna")).thenReturn(new User(1, "anna", "hash"));

        ApiException e = assertThrows(ApiException.class, () -> userService.register("anna", "geheim"));

        assertEquals(409, e.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginWithWrongPasswordIsRejected() {
        String hash = BCrypt.hashpw("richtig", BCrypt.gensalt());
        when(userRepository.findByUsername("anna")).thenReturn(new User(1, "anna", hash));

        ApiException e = assertThrows(ApiException.class, () -> userService.login("anna", "falsch"));

        assertEquals(401, e.getStatusCode());
        verify(sessionRepository, never()).save(anyString(), anyInt(), any());
    }

    @Test
    void loginWithCorrectPasswordReturnsTokenAndSavesSession() {
        String hash = BCrypt.hashpw("richtig", BCrypt.gensalt());
        when(userRepository.findByUsername("anna")).thenReturn(new User(1, "anna", hash));

        String token = userService.login("anna", "richtig");

        assertNotNull(token);
        verify(sessionRepository).save(anyString(), anyInt(), any());
    }

    @Test
    void authenticateWithUnknownTokenIsRejected() {
        when(sessionRepository.findUserByToken("gibt-es-nicht")).thenReturn(null);

        ApiException e = assertThrows(ApiException.class, () -> userService.authenticate("gibt-es-nicht"));

        assertEquals(401, e.getStatusCode());
    }
}
