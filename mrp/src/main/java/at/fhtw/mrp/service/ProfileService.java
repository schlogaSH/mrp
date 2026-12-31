package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.Rating;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.model.UserProfile;
import at.fhtw.mrp.repository.FavoriteRepository;
import at.fhtw.mrp.repository.MediaRepository;
import at.fhtw.mrp.repository.RatingRepository;
import at.fhtw.mrp.repository.UserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Logik für das Profil und die persönlichen Statistiken.
// Eigene Klasse statt in UserService, weil UserService nur für Login und Token zuständig ist.
public class ProfileService {

    private final UserRepository userRepository;
    private final RatingRepository ratingRepository;
    private final MediaRepository mediaRepository;
    private final FavoriteRepository favoriteRepository;

    public ProfileService(UserRepository userRepository, RatingRepository ratingRepository,
                          MediaRepository mediaRepository, FavoriteRepository favoriteRepository) {
        this.userRepository = userRepository;
        this.ratingRepository = ratingRepository;
        this.mediaRepository = mediaRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public UserProfile getProfile(User user) {
        User fullUser = userRepository.findById(user.getId());
        if (fullUser == null) {
            throw new ApiException(404, "User nicht gefunden");
        }
        List<Rating> ratings = ratingRepository.findByUser(user.getId());

        UserProfile profile = new UserProfile();
        profile.setId(fullUser.getId());
        profile.setUsername(fullUser.getUsername());
        profile.setEmail(fullUser.getEmail());
        profile.setTotalRatings(ratings.size());
        profile.setAverageScore(calculateAverage(ratings));
        profile.setFavoriteGenre(findFavoriteGenre(ratings));
        profile.setFavoriteCount(favoriteRepository.findMediaIdsByUser(user.getId()).size());
        return profile;
    }

    // im Profil kann man die E-Mail ändern, eine leere E-Mail löscht sie
    public UserProfile updateProfile(User user, String email) {
        if (email == null || email.isBlank()) {
            userRepository.updateEmail(user.getId(), null);
        } else if (!email.contains("@")) {
            throw new ApiException(400, "Die E-Mail-Adresse ist ungueltig");
        } else {
            userRepository.updateEmail(user.getId(), email.trim());
        }
        return getProfile(user);
    }

    // Durchschnitt der vergebenen Sterne, auf eine Kommastelle gerundet
    private double calculateAverage(List<Rating> ratings) {
        if (ratings.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Rating rating : ratings) {
            sum += rating.getStars();
        }
        return Math.round(sum * 10.0 / ratings.size()) / 10.0;
    }

    // zählt, wie oft jedes Genre bei den bewerteten Medien vorkommt, und nimmt das häufigste
    private String findFavoriteGenre(List<Rating> ratings) {
        Map<String, Integer> counts = new HashMap<>();
        String favorite = null;
        int max = 0;
        for (Rating rating : ratings) {
            MediaEntry media = mediaRepository.findById(rating.getMediaId());
            if (media == null) {
                continue;
            }
            for (String genre : media.getGenres()) {
                if (genre.isBlank()) {
                    continue;
                }
                int count = counts.getOrDefault(genre, 0) + 1;
                counts.put(genre, count);
                if (count > max) {
                    max = count;
                    favorite = genre;
                }
            }
        }
        return favorite; // null, wenn der User noch nichts bewertet hat
    }
}
