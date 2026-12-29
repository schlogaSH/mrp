package at.fhtw.mrp.repository;

import java.util.List;

// Beschreibt, was man mit Favoriten in der Datenbank machen kann
public interface FavoriteRepository {

    void add(int userId, int mediaId);

    void remove(int userId, int mediaId);

    boolean exists(int userId, int mediaId);

    // gibt die ids der favorisierten Medien zurück, neueste zuerst
    List<Integer> findMediaIdsByUser(int userId);
}
