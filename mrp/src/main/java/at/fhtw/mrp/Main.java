package at.fhtw.mrp;

import at.fhtw.mrp.handler.MediaHandler;
import at.fhtw.mrp.handler.RatingHandler;
import at.fhtw.mrp.handler.UserHandler;
import at.fhtw.mrp.repository.FavoriteRepository;
import at.fhtw.mrp.repository.MediaRepository;
import at.fhtw.mrp.repository.RatingRepository;
import at.fhtw.mrp.repository.SessionRepository;
import at.fhtw.mrp.repository.UserRepository;
import at.fhtw.mrp.repository.postgres.PostgresFavoriteRepository;
import at.fhtw.mrp.repository.postgres.PostgresMediaRepository;
import at.fhtw.mrp.repository.postgres.PostgresRatingRepository;
import at.fhtw.mrp.repository.postgres.PostgresSessionRepository;
import at.fhtw.mrp.repository.postgres.PostgresUserRepository;
import at.fhtw.mrp.service.FavoriteService;
import at.fhtw.mrp.service.MediaService;
import at.fhtw.mrp.service.ProfileService;
import at.fhtw.mrp.service.RatingService;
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
        RatingRepository ratingRepository = new PostgresRatingRepository();
        FavoriteRepository favoriteRepository = new PostgresFavoriteRepository();

        UserService userService = new UserService(userRepository, sessionRepository);
        MediaService mediaService = new MediaService(mediaRepository);
        RatingService ratingService = new RatingService(ratingRepository, mediaRepository);
        FavoriteService favoriteService = new FavoriteService(favoriteRepository, mediaRepository);
        ProfileService profileService = new ProfileService(userRepository, ratingRepository, mediaRepository, favoriteRepository);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/users", new UserHandler(userService, favoriteService, ratingService, profileService));
        server.createContext("/api/media", new MediaHandler(mediaService, ratingService, favoriteService, userService));
        server.createContext("/api/ratings", new RatingHandler(ratingService, userService));
        server.start();

        System.out.println("Server laeuft auf http://localhost:8080/api");
    }
}
