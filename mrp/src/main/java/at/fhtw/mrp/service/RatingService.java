package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.Rating;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.MediaRepository;
import at.fhtw.mrp.repository.RatingRepository;

import java.util.List;

// Logik für das Bewerten von Medien
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MediaRepository mediaRepository;

    public RatingService(RatingRepository ratingRepository, MediaRepository mediaRepository) {
        this.ratingRepository = ratingRepository;
        this.mediaRepository = mediaRepository;
    }

    // gibt die id vom neuen Rating zurück
    public int rate(int mediaId, Rating input, User user) {
        checkMediaExists(mediaId);
        checkStars(input.getStars());
        // pro User und Medium gibt es nur ein Rating, ändern geht über PUT /api/ratings/{id}
        if (ratingRepository.findByMediaAndUser(mediaId, user.getId()) != null) {
            throw new ApiException(409, "Du hast dieses Medium schon bewertet");
        }
        input.setMediaId(mediaId);
        input.setUserId(user.getId());
        input.setConfirmed(false);
        return ratingRepository.save(input);
    }

    // Kommentare sind erst sichtbar, wenn der Ersteller sie bestätigt hat.
    // Der Ersteller selbst sieht seinen Kommentar immer.
    public List<Rating> getRatingsForMedia(int mediaId, User viewer) {
        checkMediaExists(mediaId);
        List<Rating> ratings = ratingRepository.findByMedia(mediaId);
        for (Rating rating : ratings) {
            if (!rating.isConfirmed() && rating.getUserId() != viewer.getId()) {
                rating.setComment(null);
            }
        }
        return ratings;
    }

    // alle eigenen Ratings, hier sieht der User auch seine unbestätigten Kommentare
    public List<Rating> getRatingHistory(User user) {
        return ratingRepository.findByUser(user.getId());
    }

    public void update(int ratingId, Rating changes, User user) {
        Rating rating = getById(ratingId);
        checkOwner(rating, user);
        checkStars(changes.getStars());
        rating.setStars(changes.getStars());
        rating.setComment(changes.getComment());
        // ein geänderter Kommentar muss wieder neu bestätigt werden
        rating.setConfirmed(false);
        ratingRepository.update(rating);
    }

    // der Ersteller gibt seinen Kommentar frei, danach sehen ihn alle
    public void confirm(int ratingId, User user) {
        Rating rating = getById(ratingId);
        checkOwner(rating, user);
        rating.setConfirmed(true);
        ratingRepository.update(rating);
    }

    public void delete(int ratingId, User user) {
        Rating rating = getById(ratingId);
        checkOwner(rating, user);
        ratingRepository.delete(ratingId);
    }

    // ein User kann Ratings von anderen Usern liken, jedes nur einmal
    public void like(int ratingId, User user) {
        Rating rating = getById(ratingId);
        if (rating.getUserId() == user.getId()) {
            throw new ApiException(400, "Das eigene Rating kann man nicht liken");
        }
        if (ratingRepository.hasLiked(ratingId, user.getId())) {
            throw new ApiException(409, "Du hast dieses Rating schon geliked");
        }
        ratingRepository.addLike(ratingId, user.getId());
    }

    private Rating getById(int ratingId) {
        Rating rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            throw new ApiException(404, "Rating nicht gefunden");
        }
        return rating;
    }

    private void checkMediaExists(int mediaId) {
        if (mediaRepository.findById(mediaId) == null) {
            throw new ApiException(404, "Medium nicht gefunden");
        }
    }

    private void checkStars(int stars) {
        if (stars < 1 || stars > 5) {
            throw new ApiException(400, "Sterne muessen zwischen 1 und 5 liegen");
        }
    }

    // nur wer das Rating geschrieben hat, darf es ändern oder löschen
    private void checkOwner(Rating rating, User user) {
        if (rating.getUserId() != user.getId()) {
            throw new ApiException(403, "Nur der Ersteller darf dieses Rating aendern oder loeschen");
        }
    }
}
