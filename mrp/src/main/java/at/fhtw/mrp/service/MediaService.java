package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.MediaRepository;

import java.time.Year;
import java.util.List;

// Logik für die Media Eintraege
public class MediaService {

    private static final int MIN_RELEASE_YEAR = 1850;
    private static final int MAX_AGE_RESTRICTION = 18;

    private final MediaRepository mediaRepository;

    public MediaService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    public List<MediaEntry> getAll() {
        // TODO: Suche, Filter und Sortierung kommen bei der Endabgabe
        return mediaRepository.findAll();
    }

    public MediaEntry getById(int id) {
        MediaEntry media = mediaRepository.findById(id);
        if (media == null) {
            throw new ApiException(404, "Medium nicht gefunden");
        }
        return media;
    }

    // gibt die neue id zurück
    public int create(MediaEntry media, int userId) {
        validate(media);
        media.setCreatorId(userId);
        return mediaRepository.save(media);
    }

    public void update(int id, MediaEntry changes, User user) {
        MediaEntry existing = getById(id); // wirft 404, wenn es das Medium nicht gibt
        checkOwner(existing, user);
        validate(changes);
        changes.setId(id);
        changes.setCreatorId(existing.getCreatorId());
        mediaRepository.update(changes);
    }

    public void delete(int id, User user) {
        MediaEntry existing = getById(id); // wirft 404, wenn es das Medium nicht gibt
        checkOwner(existing, user);
        mediaRepository.delete(id);
    }

    // nur der User, der das Medium angelegt hat, darf es ändern oder löschen
    private void checkOwner(MediaEntry media, User user) {
        if (media.getCreatorId() != user.getId()) {
            throw new ApiException(403, "Nur der Ersteller darf dieses Medium aendern oder loeschen");
        }
    }

    private void validate(MediaEntry media) {
        if (media.getTitle() == null || media.getTitle().isBlank()) {
            throw new ApiException(400, "Titel darf nicht leer sein");
        }
        if (media.getMediaType() == null) {
            throw new ApiException(400, "Medientyp muss movie, series oder game sein");
        }
        // ein paar Jahre in die Zukunft sind erlaubt, z.B. für angekündigte Spiele
        int maxYear = Year.now().getValue() + 5;
        if (media.getReleaseYear() < MIN_RELEASE_YEAR || media.getReleaseYear() > maxYear) {
            throw new ApiException(400, "Erscheinungsjahr muss zwischen " + MIN_RELEASE_YEAR + " und " + maxYear + " liegen");
        }
        if (media.getAgeRestriction() < 0 || media.getAgeRestriction() > MAX_AGE_RESTRICTION) {
            throw new ApiException(400, "Altersbeschraenkung muss zwischen 0 und " + MAX_AGE_RESTRICTION + " liegen");
        }
    }
}
