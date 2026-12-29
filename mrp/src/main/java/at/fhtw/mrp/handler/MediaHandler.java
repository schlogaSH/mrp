package at.fhtw.mrp.handler;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.Rating;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.service.FavoriteService;
import at.fhtw.mrp.service.MediaService;
import at.fhtw.mrp.service.RatingService;
import at.fhtw.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

// Kümmert sich um alles unter /api/media
public class MediaHandler extends BaseHandler {

    private final MediaService mediaService;
    private final RatingService ratingService;
    private final FavoriteService favoriteService;
    private final UserService userService;

    public MediaHandler(MediaService mediaService, RatingService ratingService,
                        FavoriteService favoriteService, UserService userService) {
        this.mediaService = mediaService;
        this.ratingService = ratingService;
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        // zuerst schauen ob der User eingeloggt ist, sonst darf er hier gar nichts (wirft 401)
        User user = userService.authenticate(getToken(exchange));

        String method = exchange.getRequestMethod();
        // z.B. "/api/media/3" -> ["", "api", "media", "3"]
        String[] parts = exchange.getRequestURI().getPath().split("/");

        if (parts.length == 3) {
            // /api/media
            if (method.equals("GET")) {
                sendJson(exchange, 200, mediaService.getAll());
            } else if (method.equals("POST")) {
                create(exchange, user);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (parts.length == 4) {
            // /api/media/{id}
            int id = parseId(parts[3]);
            if (method.equals("GET")) {
                sendJson(exchange, 200, mediaService.getById(id));
            } else if (method.equals("PUT")) {
                update(exchange, id, user);
            } else if (method.equals("DELETE")) {
                mediaService.delete(id, user);
                sendEmpty(exchange, 204);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (parts.length == 5 && parts[4].equals("rate")) {
            // /api/media/{id}/rate
            int id = parseId(parts[3]);
            if (method.equals("POST")) {
                rate(exchange, id, user);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (parts.length == 5 && parts[4].equals("ratings")) {
            // /api/media/{id}/ratings
            int id = parseId(parts[3]);
            if (method.equals("GET")) {
                sendJson(exchange, 200, ratingService.getRatingsForMedia(id, user));
            } else {
                methodNotAllowed(exchange);
            }
        } else if (parts.length == 5 && parts[4].equals("favorite")) {
            // /api/media/{id}/favorite
            int id = parseId(parts[3]);
            if (method.equals("POST")) {
                favoriteService.addFavorite(id, user);
                sendMessage(exchange, 201, "Zu Favoriten hinzugefuegt");
            } else if (method.equals("DELETE")) {
                favoriteService.removeFavorite(id, user);
                sendEmpty(exchange, 204);
            } else {
                methodNotAllowed(exchange);
            }
        } else {
            sendMessage(exchange, 404, "Route nicht gefunden");
        }
    }

    private void create(HttpExchange exchange, User user) throws IOException {
        MediaEntry media = mapper.readValue(readBody(exchange), MediaEntry.class);
        int newId = mediaService.create(media, user.getId());
        sendJson(exchange, 201, Map.of("id", newId));
    }

    private void update(HttpExchange exchange, int id, User user) throws IOException {
        MediaEntry media = mapper.readValue(readBody(exchange), MediaEntry.class);
        mediaService.update(id, media, user);
        sendMessage(exchange, 200, "Medium aktualisiert");
    }

    private void rate(HttpExchange exchange, int mediaId, User user) throws IOException {
        Rating rating = mapper.readValue(readBody(exchange), Rating.class);
        int newId = ratingService.rate(mediaId, rating, user);
        sendJson(exchange, 201, Map.of("id", newId));
    }

    private int parseId(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Die id muss eine Zahl sein");
        }
    }
}
