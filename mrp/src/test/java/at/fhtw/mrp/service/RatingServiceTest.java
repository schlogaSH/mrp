package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.Rating;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.MediaRepository;
import at.fhtw.mrp.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testet die Regeln für Ratings: nur ein Rating pro Medium, versteckte Kommentare
class RatingServiceTest {

    private RatingRepository ratingRepository;
    private MediaRepository mediaRepository;
    private RatingService ratingService;

    private final User anna = new User(1, "anna", "hash");
    private final User bob = new User(2, "bob", "hash");

    @BeforeEach
    void setUp() {
        ratingRepository = mock(RatingRepository.class);
        mediaRepository = mock(MediaRepository.class);
        ratingService = new RatingService(ratingRepository, mediaRepository);

        // Medium 5 gibt es in allen Tests
        when(mediaRepository.findById(5)).thenReturn(new MediaEntry());
    }

    private Rating rating(int userId, int stars, String comment, boolean confirmed) {
        Rating rating = new Rating();
        rating.setMediaId(5);
        rating.setUserId(userId);
        rating.setStars(stars);
        rating.setComment(comment);
        rating.setConfirmed(confirmed);
        return rating;
    }

    @Test
    void rateSameMediaTwiceIsRejected() {
        when(ratingRepository.findByMediaAndUser(5, bob.getId())).thenReturn(rating(bob.getId(), 4, null, false));

        ApiException e = assertThrows(ApiException.class,
                () -> ratingService.rate(5, rating(bob.getId(), 5, "nochmal", false), bob));

        assertEquals(409, e.getStatusCode());
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void unconfirmedCommentIsHiddenFromOtherUsers() {
        Rating unconfirmed = rating(bob.getId(), 5, "Super Film", false);
        when(ratingRepository.findByMedia(5)).thenReturn(List.of(unconfirmed));

        List<Rating> result = ratingService.getRatingsForMedia(5, anna);

        assertNull(result.get(0).getComment());
        assertEquals(5, result.get(0).getStars()); // die Sterne sieht man trotzdem
    }
}
