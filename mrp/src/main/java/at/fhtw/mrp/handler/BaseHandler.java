package at.fhtw.mrp.handler;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.exception.DatabaseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

// Gemeinsame Hilfsmethoden für alle Handler, damit ich das nicht überall neu schreiben muss
public abstract class BaseHandler implements HttpHandler {

    // JavaTimeModule wird gebraucht, damit Jackson LocalDateTime (z.B. createdAt) in JSON umwandeln kann.
    // Ohne WRITE_DATES_AS_TIMESTAMPS kommt das Datum als lesbarer Text, z.B. "2026-12-27T14:30:00"
    protected final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // Hier werden alle Fehler an einer Stelle in den passenden Statuscode übersetzt.
    // Die einzelnen Handler schreiben nur noch handleRequest.
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            handleRequest(exchange);
        } catch (ApiException e) {
            sendMessage(exchange, e.getStatusCode(), e.getMessage());
        } catch (JsonProcessingException e) {
            sendMessage(exchange, 400, "Ungueltiges JSON");
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + ": " + e.getCause().getMessage());
            sendMessage(exchange, 500, "Datenbankfehler");
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(exchange, 500, "Interner Serverfehler");
        }
    }

    protected abstract void handleRequest(HttpExchange exchange) throws IOException;

    // liest den Body vom Request als Text ein
    protected String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    // schickt eine Antwort als JSON zurück
    protected void sendJson(HttpExchange exchange, int status, Object data) throws IOException {
        String json = mapper.writeValueAsString(data);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // für einfache Meldungen wie {"message": "..."}
    protected void sendMessage(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("message", message));
    }

    // Antwort ohne Body, z.B. bei 204 No Content
    protected void sendEmpty(HttpExchange exchange, int status) throws IOException {
        exchange.sendResponseHeaders(status, -1);
        exchange.close();
    }

    protected void methodNotAllowed(HttpExchange exchange) throws IOException {
        sendMessage(exchange, 405, "Methode nicht erlaubt");
    }

    // holt den Token aus dem Header "Authorization: Bearer <token>"
    protected String getToken(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        return header.substring(7);
    }
}
