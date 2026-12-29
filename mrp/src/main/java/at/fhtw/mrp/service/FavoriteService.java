package at.fhtw.mrp.service;

import at.fhtw.mrp.exception.ApiException;
import at.fhtw.mrp.model.User;
import at.fhtw.mrp.repository.FavoriteRepository;
import at.fhtw.mrp.repository.MediaRepository;

// Logik für Favoriten
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final MediaRepository mediaRepository;

    public FavoriteService(FavoriteRepository favoriteRepository, MediaRepository mediaRepository) {
        this.favoriteRepository = favoriteRepository;
        this.mediaRepository = mediaRepository;
    }

    public void addFavorite(int mediaId, User user) {
        checkMediaExists(mediaId);
        if (favoriteRepository.exists(user.getId(), mediaId)) {
            throw new ApiException(409, "Medium ist schon in deinen Favoriten");
        }
        favoriteRepository.add(user.getId(), mediaId);
    }

    public void removeFavorite(int mediaId, User user) {
        checkMediaExists(mediaId);
        if (!favoriteRepository.exists(user.getId(), mediaId)) {
            throw new ApiException(404, "Medium ist nicht in deinen Favoriten");
        }
        favoriteRepository.remove(user.getId(), mediaId);
    }

    private void checkMediaExists(int mediaId) {
        if (mediaRepository.findById(mediaId) == null) {
            throw new ApiException(404, "Medium nicht gefunden");
        }
    }
}
