package at.fhtw.mrp.handler;

import at.fhtw.mrp.model.User;
import at.fhtw.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

// Kümmert sich um alles unter /api/users
public class UserHandler extends BaseHandler {

    private final UserService userService;

    public UserHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (method.equals("POST") && path.equals("/api/users/register")) {
                register(exchange);
            } else if (method.equals("POST") && path.equals("/api/users/login")) {
                login(exchange);
            } else {
                // TODO: Profil, Rating-Verlauf und Favoriten kommen bei der Endabgabe
                sendMessage(exchange, 404, "Route nicht gefunden");
            }
        } catch (Exception e) {
            // falls irgendwas schief geht, z.B. kaputtes JSON
            sendMessage(exchange, 400, "Ungueltige Anfrage");
        }
    }

    private void register(HttpExchange exchange) throws IOException {
        User input = mapper.readValue(readBody(exchange), User.class);
        if (userService.register(input.getUsername(), input.getPassword())) {
            sendMessage(exchange, 201, "User registriert");
        } else {
            sendMessage(exchange, 409, "Username schon vergeben oder Daten fehlen");
        }
    }

    private void login(HttpExchange exchange) throws IOException {
        User input = mapper.readValue(readBody(exchange), User.class);
        String token = userService.login(input.getUsername(), input.getPassword());
        if (token == null) {
            sendMessage(exchange, 401, "Username oder Passwort falsch");
        } else {
            sendJson(exchange, 200, Map.of("token", token));
        }
    }
}
