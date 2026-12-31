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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testet die Berechnung der Statistiken im Profil
class ProfileServiceTest {

    private UserRepository userRepository;
    private RatingRepository ratingRepository;
    private MediaRepository mediaRepository;
    private FavoriteRepository favoriteRepository;
    private ProfileService profileService;

    private final User anna = new User(1, "anna", "hash");

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        ratingRepository = mock(RatingRepository.class);
        mediaRepository = mock(MediaRepository.class);
        favoriteRepository = mock(FavoriteRepository.class);
        profileService = new ProfileService(userRepository, ratingRepository, mediaRepository, favoriteRepository);

        when(userRepository.findById(1)).thenReturn(anna);
    }

    private Rating rating(int mediaId, int stars) {
        Rating rating = new Rating();
        rating.setMediaId(mediaId);
        rating.setUserId(anna.getId());
        rating.setStars(stars);
        return rating;
    }

    private MediaEntry media(List<String> genres) {
        MediaEntry media = new MediaEntry();
        media.setGenres(genres);
        return media;
    }

    @Test
    void profileCalculatesStatisticsFromRatings() {
        when(ratingRepository.findByUser(1)).thenReturn(List.of(rating(10, 4), rating(11, 5)));
        when(mediaRepository.findById(10)).thenReturn(media(List.of("sci-fi", "thriller")));
        when(mediaRepository.findById(11)).thenReturn(media(List.of("sci-fi")));
        when(favoriteRepository.findMediaIdsByUser(1)).thenReturn(List.of(10));

        UserProfile profile = profileService.getProfile(anna);

        assertEquals(2, profile.getTotalRatings());
        assertEquals(4.5, profile.getAverageScore());
        assertEquals("sci-fi", profile.getFavoriteGenre());
        assertEquals(1, profile.getFavoriteCount());
    }

    @Test
    void profileWithoutRatingsHasEmptyStatistics() {
        when(ratingRepository.findByUser(1)).thenReturn(List.of());
        when(favoriteRepository.findMediaIdsByUser(1)).thenReturn(List.of());

        UserProfile profile = profileService.getProfile(anna);

        assertEquals(0, profile.getTotalRatings());
        assertEquals(0.0, profile.getAverageScore());
        assertNull(profile.getFavoriteGenre());
    }

    @Test
    void updateProfileWithInvalidEmailIsRejected() {
        ApiException e = assertThrows(ApiException.class, () -> profileService.updateProfile(anna, "keine-email"));

        assertEquals(400, e.getStatusCode());
        verify(userRepository, never()).updateEmail(anyInt(), any());
    }
}
