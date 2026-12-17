package at.fhtw.mrp;

import at.fhtw.mrp.handler.MediaHandler;
import at.fhtw.mrp.handler.UserHandler;
import at.fhtw.mrp.repository.MediaRepository;
import at.fhtw.mrp.repository.SessionRepository;
import at.fhtw.mrp.repository.UserRepository;
import at.fhtw.mrp.repository.postgres.PostgresMediaRepository;
import at.fhtw.mrp.repository.postgres.PostgresSessionRepository;
import at.fhtw.mrp.repository.postgres.PostgresUserRepository;
import at.fhtw.mrp.service.MediaService;
import at.fhtw.mrp.service.UserService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws IOException {
        // Objekte zusammenbauen: Repository -> Service -> Handler
        // Nur hier wird entschieden, welche Implementierung verwendet wird
        UserRepository userRepository = new PostgresUserRepository();
        SessionRepository sessionRepository = new PostgresSessionRepository();
        MediaRepository mediaRepository = new PostgresMediaRepository();

        UserService userService = new UserService(userRepository, sessionRepository);
        MediaService mediaService = new MediaService(mediaRepository);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/users", new UserHandler(userService));
        server.createContext("/api/media", new MediaHandler(mediaService, userService));
        server.start();

        System.out.println("Server laeuft auf http://localhost:8080/api");
    }
}
