package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.MediaEntry;
import at.fhtw.mrp.repository.MediaRepository;

import java.util.List;

// Logik für die Media Eintraege
public class MediaService {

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

    public void update(int id, MediaEntry changes) {
        MediaEntry existing = getById(id); // wirft 404, wenn es das Medium nicht gibt
        validate(changes);
        changes.setId(id);
        changes.setCreatorId(existing.getCreatorId());
        mediaRepository.update(changes);
    }

    public void delete(int id) {
        getById(id); // wirft 404, wenn es das Medium nicht gibt
        mediaRepository.delete(id);
    }

    private void validate(MediaEntry media) {
        if (media.getTitle() == null || media.getTitle().isBlank()) {
            throw new ApiException(400, "Titel darf nicht leer sein");
        }
        if (media.getMediaType() == null) {
            throw new ApiException(400, "Medientyp muss movie, series oder game sein");
        }
    }
}
