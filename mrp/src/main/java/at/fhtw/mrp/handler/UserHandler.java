package at.fhtw.mrp.handler;

import at.fhtw.mrp.model.User;
import at.fhtw.mrp.service.FavoriteService;
import at.fhtw.mrp.service.ProfileService;
import at.fhtw.mrp.service.RatingService;
import at.fhtw.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

// Kümmert sich um alles unter /api/users
public class UserHandler extends BaseHandler {

    private final UserService userService;
    private final FavoriteService favoriteService;
    private final RatingService ratingService;
    private final ProfileService profileService;

    public UserHandler(UserService userService, FavoriteService favoriteService,
                       RatingService ratingService, ProfileService profileService) {
        this.userService = userService;
        this.favoriteService = favoriteService;
        this.ratingService = ratingService;
        this.profileService = profileService;
    }

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (path.equals("/api/users/register")) {
            if (method.equals("POST")) {
                register(exchange);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (path.equals("/api/users/login")) {
            if (method.equals("POST")) {
                login(exchange);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (path.equals("/api/users/logout")) {
            if (method.equals("POST")) {
                userService.logout(getToken(exchange));
                sendEmpty(exchange, 204);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (path.equals("/api/users/favorites")) {
            if (method.equals("GET")) {
                User user = userService.authenticate(getToken(exchange));
                sendJson(exchange, 200, favoriteService.getFavorites(user));
            } else {
                methodNotAllowed(exchange);
            }
        } else if (path.equals("/api/users/ratings")) {
            if (method.equals("GET")) {
                User user = userService.authenticate(getToken(exchange));
                sendJson(exchange, 200, ratingService.getRatingHistory(user));
            } else {
                methodNotAllowed(exchange);
            }
        } else if (path.equals("/api/users/profile")) {
            if (method.equals("GET")) {
                User user = userService.authenticate(getToken(exchange));
                sendJson(exchange, 200, profileService.getProfile(user));
            } else if (method.equals("PUT")) {
                User user = userService.authenticate(getToken(exchange));
                User input = mapper.readValue(readBody(exchange), User.class);
                sendJson(exchange, 200, profileService.updateProfile(user, input.getEmail()));
            } else {
                methodNotAllowed(exchange);
            }
        } else {
            sendMessage(exchange, 404, "Route nicht gefunden");
        }
    }

    private void register(HttpExchange exchange) throws IOException {
        User input = mapper.readValue(readBody(exchange), User.class);
        userService.register(input.getUsername(), input.getPassword());
        sendMessage(exchange, 201, "User registriert");
    }

    private void login(HttpExchange exchange) throws IOException {
        User input = mapper.readValue(readBody(exchange), User.class);
        String token = userService.login(input.getUsername(), input.getPassword());
        sendJson(exchange, 200, Map.of("token", token));
    }
}
