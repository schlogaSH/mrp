package at.fhtw.mrp.handler;

import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.service.MediaService;
import at.fhtw.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

// Kümmert sich um alles unter /api/media
public class MediaHandler extends BaseHandler {

    private final MediaService mediaService;
    private final UserService userService;

    public MediaHandler(MediaService mediaService, UserService userService) {
        this.mediaService = mediaService;
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // zuerst schauen ob der User eingeloggt ist, sonst darf er hier gar nichts
        User user = userService.getUserByToken(getToken(exchange));
        if (user == null) {
            sendMessage(exchange, 401, "Kein gueltiger Token");
            return;
        }

        String method = exchange.getRequestMethod();
        // z.B. "/api/media/3" -> ["", "api", "media", "3"]
        String[] parts = exchange.getRequestURI().getPath().split("/");

        try {
            if (parts.length == 3) {
                // /api/media
                if (method.equals("GET")) {
                    sendJson(exchange, 200, mediaService.getAll());
                } else if (method.equals("POST")) {
                    create(exchange, user);
                } else {
                    sendMessage(exchange, 405, "Methode nicht erlaubt");
                }
            } else if (parts.length == 4) {
                // /api/media/{id}
                int id = Integer.parseInt(parts[3]);
                if (method.equals("GET")) {
                    getOne(exchange, id);
                } else if (method.equals("PUT")) {
                    update(exchange, id);
                } else if (method.equals("DELETE")) {
                    delete(exchange, id);
                } else {
                    sendMessage(exchange, 405, "Methode nicht erlaubt");
                }
            } else {
                // TODO: /rate und /favorite kommen bei der Endabgabe
                sendMessage(exchange, 404, "Route nicht gefunden");
            }
        } catch (NumberFormatException e) {
            sendMessage(exchange, 400, "Die id muss eine Zahl sein");
        } catch (Exception e) {
            sendMessage(exchange, 400, "Ungueltige Anfrage");
        }
    }

    private void getOne(HttpExchange exchange, int id) throws IOException {
        MediaEntry media = mediaService.getById(id);
        if (media == null) {
            sendMessage(exchange, 404, "Medium nicht gefunden");
        } else {
            sendJson(exchange, 200, media);
        }
    }

    private void create(HttpExchange exchange, User user) throws IOException {
        MediaEntry media = mapper.readValue(readBody(exchange), MediaEntry.class);
        int newId = mediaService.create(media, user.getId());
        if (newId == -1) {
            sendMessage(exchange, 400, "Medium konnte nicht angelegt werden");
        } else {
            sendJson(exchange, 201, Map.of("id", newId));
        }
    }

    private void update(HttpExchange exchange, int id) throws IOException {
        MediaEntry media = mapper.readValue(readBody(exchange), MediaEntry.class);
        if (mediaService.update(id, media)) {
            sendMessage(exchange, 200, "Medium aktualisiert");
        } else {
            sendMessage(exchange, 400, "Medium nicht gefunden oder Daten ungueltig");
        }
    }

    private void delete(HttpExchange exchange, int id) throws IOException {
        if (mediaService.delete(id)) {
            sendEmpty(exchange, 204);
        } else {
            sendMessage(exchange, 404, "Medium nicht gefunden");
        }
    }
}
