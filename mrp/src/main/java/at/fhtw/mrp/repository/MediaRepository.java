package at.fhtw.mrp.repository;

import at.fhtw.mrp.model.MediaEntry;

import java.util.List;

// Beschreibt, was man mit Medien in der Datenbank machen kann
public interface MediaRepository {

    List<MediaEntry> findAll();

    // gibt null zurück, wenn es das Medium nicht gibt
    MediaEntry findById(int id);

    // gibt die neue id zurück
    int save(MediaEntry media);

    void update(MediaEntry media);

    void delete(int id);
}
