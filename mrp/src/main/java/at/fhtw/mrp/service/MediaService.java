package at.fhtw.mrp.service;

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
        return mediaRepository.findById(id);
    }

    // gibt die neue id zurück, -1 wenn etwas nicht passt
    public int create(MediaEntry media, int userId) {
        if (!isValid(media)) {
            return -1;
        }
        media.setCreatorId(userId);
        return mediaRepository.save(media);
    }

    public boolean update(int id, MediaEntry media) {
        if (!isValid(media) || mediaRepository.findById(id) == null) {
            return false;
        }
        // TODO: spaeter prüfen ob der eingeloggte User auch der Ersteller ist
        media.setId(id);
        return mediaRepository.update(media);
    }

    public boolean delete(int id) {
        // TODO: auch hier später prüfen ob der User der Ersteller ist
        return mediaRepository.delete(id);
    }

    // Titel und Typ müssen immer dabei sein
    private boolean isValid(MediaEntry media) {
        if (media.getTitle() == null || media.getTitle().isBlank()) {
            return false;
        }
        return media.getMediaType() != null;
    }
}
