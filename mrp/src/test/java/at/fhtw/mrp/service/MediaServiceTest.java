package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.MediaType;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.MediaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testet die Regeln für Media Einträge: Eigentümer, nicht gefunden, creatorId
class MediaServiceTest {

    private MediaRepository mediaRepository;
    private MediaService mediaService;

    private final User anna = new User(1, "anna", "hash");
    private final User bob = new User(2, "bob", "hash");

    @BeforeEach
    void setUp() {
        mediaRepository = mock(MediaRepository.class);
        mediaService = new MediaService(mediaRepository);
    }

    // erstellt ein gültiges Medium, damit die Tests kurz bleiben
    private MediaEntry validMedia() {
        MediaEntry media = new MediaEntry();
        media.setTitle("Inception");
        media.setMediaType(MediaType.MOVIE);
        media.setReleaseYear(2010);
        media.setAgeRestriction(12);
        return media;
    }

    @Test
    void updateByOtherUserIsForbidden() {
        MediaEntry existing = validMedia();
        existing.setId(5);
        existing.setCreatorId(anna.getId());
        when(mediaRepository.findById(5)).thenReturn(existing);

        ApiException e = assertThrows(ApiException.class, () -> mediaService.update(5, validMedia(), bob));

        assertEquals(403, e.getStatusCode());
        verify(mediaRepository, never()).update(any());
    }

    @Test
    void updateOfUnknownMediaReturnsNotFound() {
        when(mediaRepository.findById(99)).thenReturn(null);

        ApiException e = assertThrows(ApiException.class, () -> mediaService.update(99, validMedia(), anna));

        assertEquals(404, e.getStatusCode());
    }

    @Test
    void createSetsCreatorIdFromLoggedInUser() {
        MediaEntry media = validMedia();
        media.setCreatorId(99); // ein Client versucht eine fremde creatorId mitzuschicken
        when(mediaRepository.save(media)).thenReturn(7);

        int newId = mediaService.create(media, anna.getId());

        assertEquals(7, newId);
        assertEquals(anna.getId(), media.getCreatorId());
    }
}
