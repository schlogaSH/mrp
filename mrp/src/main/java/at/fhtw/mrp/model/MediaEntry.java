package at.fhtw.mrp.model;

import java.util.ArrayList;
import java.util.List;

// Ein Film, eine Serie oder ein Spiel
public class MediaEntry {

    private int id;
    private String title;
    private String description;
    private MediaType mediaType;
    private int releaseYear;
    private List<String> genres = new ArrayList<>();
    private int ageRestriction;
    private int creatorId; // wer den Eintrag angelegt hat
    private double averageScore; // Durchschnitt aller Ratings, wird beim Laden berechnet
    private int favoriteCount; // wie viele User das Medium als Favorit haben, wird beim Laden gezählt

    public MediaEntry() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public MediaType getMediaType() { return mediaType; }
    public void setMediaType(MediaType mediaType) { this.mediaType = mediaType; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public List<String> getGenres() { return genres; }
    public void setGenres(List<String> genres) { this.genres = genres; }

    public int getAgeRestriction() { return ageRestriction; }
    public void setAgeRestriction(int ageRestriction) { this.ageRestriction = ageRestriction; }

    public int getCreatorId() { return creatorId; }
    public void setCreatorId(int creatorId) { this.creatorId = creatorId; }

    public double getAverageScore() { return averageScore; }
    public void setAverageScore(double averageScore) { this.averageScore = averageScore; }

    public int getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(int favoriteCount) { this.favoriteCount = favoriteCount; }
}
