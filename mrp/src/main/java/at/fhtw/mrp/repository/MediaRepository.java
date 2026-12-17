package at.fhtw.mrp.repository;

import at.fhtw.mrp.model.MediaEntry;

import java.util.List;

// Beschreibt, was man mit Medien in der Datenbank machen kann
public interface MediaRepository {

    List<MediaEntry> findAll();

    MediaEntry findById(int id);

    int save(MediaEntry media);

    boolean update(MediaEntry media);

    boolean delete(int id);
}
