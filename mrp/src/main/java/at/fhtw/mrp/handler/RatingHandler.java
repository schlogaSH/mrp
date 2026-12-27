package at.fhtw.mrp.handler;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.Rating;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.service.RatingService;
import at.fhtw.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

// Kümmert sich um alles unter /api/ratings
public class RatingHandler extends BaseHandler {

    private final RatingService ratingService;
    private final UserService userService;

    public RatingHandler(RatingService ratingService, UserService userService) {
        this.ratingService = ratingService;
        this.userService = userService;
    }

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        User user = userService.authenticate(getToken(exchange));

        String method = exchange.getRequestMethod();
        // z.B. "/api/ratings/3" -> ["", "api", "ratings", "3"]
        String[] parts = exchange.getRequestURI().getPath().split("/");

        if (parts.length == 4) {
            int id = parseId(parts[3]);
            if (method.equals("PUT")) {
                Rating changes = mapper.readValue(readBody(exchange), Rating.class);
                ratingService.update(id, changes, user);
                sendMessage(exchange, 200, "Rating aktualisiert");
            } else if (method.equals("DELETE")) {
                ratingService.delete(id, user);
                sendEmpty(exchange, 204);
            } else {
                methodNotAllowed(exchange);
            }
        } else if (parts.length == 5 && parts[4].equals("confirm")) {
            // /api/ratings/{id}/confirm
            int id = parseId(parts[3]);
            if (method.equals("POST")) {
                ratingService.confirm(id, user);
                sendMessage(exchange, 200, "Kommentar bestaetigt");
            } else {
                methodNotAllowed(exchange);
            }
        } else if (parts.length == 5 && parts[4].equals("like")) {
            // /api/ratings/{id}/like
            int id = parseId(parts[3]);
            if (method.equals("POST")) {
                ratingService.like(id, user);
                sendMessage(exchange, 201, "Rating geliked");
            } else {
                methodNotAllowed(exchange);
            }
        } else {
            sendMessage(exchange, 404, "Route nicht gefunden");
        }
    }

    private int parseId(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Die id muss eine Zahl sein");
        }
    }
}
