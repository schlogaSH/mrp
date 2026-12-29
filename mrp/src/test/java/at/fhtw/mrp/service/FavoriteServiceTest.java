package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.FavoriteRepository;
import at.fhtw.mrp.repository.MediaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testet die Regeln für Favoriten
class FavoriteServiceTest {

    private FavoriteRepository favoriteRepository;
    private MediaRepository mediaRepository;
    private FavoriteService favoriteService;

    private final User anna = new User(1, "anna", "hash");

    @BeforeEach
    void setUp() {
        favoriteRepository = mock(FavoriteRepository.class);
        mediaRepository = mock(MediaRepository.class);
        favoriteService = new FavoriteService(favoriteRepository, mediaRepository);
    }

    private MediaEntry media(int id, String title) {
        MediaEntry media = new MediaEntry();
        media.setId(id);
        media.setTitle(title);
        return media;
    }

    @Test
    void addSameFavoriteTwiceIsRejected() {
        when(mediaRepository.findById(3)).thenReturn(media(3, "Inception"));
        when(favoriteRepository.exists(anna.getId(), 3)).thenReturn(true);

        ApiException e = assertThrows(ApiException.class, () -> favoriteService.addFavorite(3, anna));

        assertEquals(409, e.getStatusCode());
        verify(favoriteRepository, never()).add(anyInt(), anyInt());
    }

    @Test
    void getFavoritesReturnsAllFavoritedMedia() {
        when(favoriteRepository.findMediaIdsByUser(anna.getId())).thenReturn(List.of(3, 4));
        when(mediaRepository.findById(3)).thenReturn(media(3, "Inception"));
        when(mediaRepository.findById(4)).thenReturn(media(4, "Dark"));

        List<MediaEntry> favorites = favoriteService.getFavorites(anna);

        assertEquals(2, favorites.size());
        assertEquals("Inception", favorites.get(0).getTitle());
        assertEquals("Dark", favorites.get(1).getTitle());
    }
}
