package at.fhtw.mrp.repository;

import at.fhtw.mrp.model.Rating;

import java.util.List;

// Beschreibt, was man mit Ratings in der Datenbank machen kann
public interface RatingRepository {

    // gibt die neue id zurück
    int save(Rating rating);

    // gibt null zurück, wenn es das Rating nicht gibt
    Rating findById(int id);

    // gibt null zurück, wenn der User dieses Medium noch nicht bewertet hat
    Rating findByMediaAndUser(int mediaId, int userId);

    List<Rating> findByMedia(int mediaId);

    // alle Ratings von einem User, neueste zuerst
    List<Rating> findByUser(int userId);

    void update(Rating rating);

    void delete(int id);

    boolean hasLiked(int ratingId, int userId);

    void addLike(int ratingId, int userId);
}
